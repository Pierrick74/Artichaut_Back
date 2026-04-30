package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.in.web.adress.Adress;
import com.hotelArtichaut.back.adapter.in.web.booking.FullBookingRequest;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingJpaRepository;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import com.hotelArtichaut.back.domain.exception.OptionBookingNotFoundException;
import com.hotelArtichaut.back.domain.model.*;
import com.hotelArtichaut.back.domain.port.in.RoomTypeQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.booking.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.booking.BookingQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.client.ClientQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.option.OptionQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.user.UserQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.RoomRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDomainService implements BookingCommandUseCase, BookingQueryUseCase {

    private final BookingJpaRepository bookingJpaRepository;
    private final OptionBookingJpaRepository optionBookingJpaRepository;
    private final OptionQueryUseCase optionQueryUseCase;
    private final PromocodeQueryUseCase promocodeQueryUseCase;
    private final RoomTypeQueryUseCase roomTypeQueryUseCase;
    private final RoomRepositoryPort roomRepositoryPort;
    private final ClientQueryUseCase clientQueryUseCase;
    private final ClientCommandUseCase clientCommandUseCase;
    private final UserQueryUseCase userQueryUseCase;

    public BookingDomainService(BookingJpaRepository bookingJpaRepository,
                                OptionBookingJpaRepository optionBookingJpaRepository,
                                OptionQueryUseCase optionQueryUseCase,
                                PromocodeQueryUseCase promocodeQueryUseCase,
                                RoomTypeQueryUseCase roomTypeQueryUseCase,
                                RoomRepositoryPort roomRepositoryPort,
                                ClientQueryUseCase clientQueryUseCase,
                                ClientCommandUseCase clientCommandUseCase,
                                UserQueryUseCase userQueryUseCase) {
        this.bookingJpaRepository = bookingJpaRepository;
        this.optionBookingJpaRepository = optionBookingJpaRepository;
        this.optionQueryUseCase = optionQueryUseCase;
        this.promocodeQueryUseCase = promocodeQueryUseCase;
        this.roomTypeQueryUseCase = roomTypeQueryUseCase;
        this.roomRepositoryPort = roomRepositoryPort;
        this.clientQueryUseCase = clientQueryUseCase;
        this.clientCommandUseCase = clientCommandUseCase;
        this.userQueryUseCase = userQueryUseCase;
    }

    @Override
    public Booking create(Booking booking) {
        RoomType roomType = roomTypeQueryUseCase.getByName(booking.getRoomTypeName());

        Room selectedRoom = roomRepositoryPort.findAvailableByType(roomType.getIdType()).stream()
                .filter(room -> !bookingJpaRepository.existsConflictForRoom(room.getIdRoom(), booking.getBeginDate(), booking.getEndDate()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Aucune chambre disponible pour ce type"));
        booking.setIdRoom(selectedRoom.getIdRoom());

        if (bookingJpaRepository.existsConflictForClient(booking.getIdClient(), booking.getBeginDate(), booking.getEndDate())) {
            throw new IllegalArgumentException("réservation déjà présente pour ce client");
        }

        float promoReduction = 0f;
        if (booking.getPromocodeName() != null && !booking.getPromocodeName().isEmpty()) {
            try {
                Promocode promo = promocodeQueryUseCase.getByName(booking.getPromocodeName());
                if (!promocodeQueryUseCase.isValid(booking.getPromocodeName(), LocalDate.now())) {
                    throw new IllegalArgumentException("promocode inconnu ou dépassé");
                }
                booking.setIdPromoCode(promo.getId());
                promoReduction = promo.getReduction();
            } catch (com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException e) {
                throw new IllegalArgumentException("promocode inconnu ou dépassé");
            }
        }

        long nights = ChronoUnit.DAYS.between(booking.getBeginDate(), booking.getEndDate());
        int basePrice = (int) (roomType.getPriceRoom() * nights);
        int optionsTotal = computeOptionsTotalFromCatalog(booking.getOptionBookings(), nights, booking.getPersonCount());
        int finalPrice = Math.round((basePrice + optionsTotal) * (1 - promoReduction / 100f));

        booking.setBookingPrice(finalPrice);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        Booking saved = bookingJpaRepository.save(booking);

        saveOptionBookings(saved.getId(), booking.getOptionBookings());

        return getById(saved.getId());
    }

    @Override
    @Transactional
    public Booking createFullBooking(int userId, FullBookingRequest request) {
        // Trouver ou créer le client
        Optional<Client> existingClient = clientQueryUseCase.findByUserId(userId);
        Client client;

        Adress personalAdress = new Adress(
                request.getCodePostal(),
                request.getAdresse(),
                request.getVille(),
                request.getPays()
        );

        Adress professionalAdress = null;
        if (request.isAdressePro() && request.getSociete() != null && !request.getSociete().isEmpty()) {
            professionalAdress = new Adress(
                    request.getCodePostal(),
                    request.getAdresse(),
                    request.getVille(),
                    request.getPays()
            );
        }

        String phoneStr = request.getTelephone() != null ? request.getTelephone().replaceAll("[^0-9]", "") : "0";
        int phoneNumber = 0;
        try {
            phoneNumber = Integer.parseInt(phoneStr);
        } catch (NumberFormatException ignored) {}

        if (existingClient.isPresent()) {
            client = existingClient.get();
            client.setPersonalAdressClient(personalAdress);
            client.setProfessionalAdressClient(professionalAdress);
            client.setPhoneNumberClient(phoneNumber);
            client.setGenderClient(request.getGenderClient());
            client.setGdprConsentDateClient(LocalDate.now());
            if (request.getBirthdayClient() != null) {
                client.setBirthdayClient(request.getBirthdayClient());
            }
            client = clientCommandUseCase.update(client.getIdClient(), client);
        } else {
            client = new Client(
                    0,
                    userId,
                    request.getBirthdayClient(),
                    personalAdress,
                    professionalAdress,
                    phoneNumber,
                    null,
                    null,
                    0,
                    0,
                    LocalDate.now(),
                    LocalDate.now().plusYears(3),
                    false,
                    null,
                    false,
                    request.getGenderClient()
            );
            client = clientCommandUseCase.save(client);
        }

        // Construire les options
        List<OptionBooking> optionBookings = new ArrayList<>();
        if (request.getOptions() != null) {
            optionBookings = request.getOptions().stream()
                    .map(o -> new OptionBooking(null, null, o.getOptionName(), null, o.getOptionQuantity(), null))
                    .toList();
        }

        String promocode = (request.getPromocode() != null && !request.getPromocode().isEmpty())
                ? request.getPromocode()
                : null;

        // Créer le booking
        Booking booking = new Booking(
                0,
                client.getIdClient(),
                0,
                request.getRoomType(),
                request.getBeginDate(),
                request.getEndDate(),
                request.getNombrePersonnes(),
                0,
                false,
                request.isAdressePro(),
                0,
                promocode,
                null,
                null,
                null,
                optionBookings
        );

        return create(booking);
    }

    @Override
    public Booking update(int id, Booking booking) {
        Booking existing = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setId(id);
        booking.setPaymentStatus(existing.getPaymentStatus());

        RoomType roomType = roomTypeQueryUseCase.getByName(booking.getRoomTypeName());
        List<Room> availableRooms = roomRepositoryPort.findAvailableByType(roomType.getIdType());

        Room selectedRoom = availableRooms.stream()
                .filter(room -> room.getIdRoom() == existing.getIdRoom()
                        || !bookingJpaRepository.existsConflictForRoom(room.getIdRoom(), booking.getBeginDate(), booking.getEndDate()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Aucune chambre disponible pour ce type"));

        booking.setIdRoom(selectedRoom.getIdRoom());

        if (booking.getPromocodeName() != null && !booking.getPromocodeName().isEmpty()) {
            try {
                Promocode promo = promocodeQueryUseCase.getByName(booking.getPromocodeName());
                if (!promocodeQueryUseCase.isValid(booking.getPromocodeName(), LocalDate.now())) {
                    throw new IllegalArgumentException("promocode inconnu ou dépassé");
                }
                booking.setIdPromoCode(promo.getId());
            } catch (com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException e) {
                throw new IllegalArgumentException("promocode inconnu ou dépassé");
            }
        }

        return bookingJpaRepository.save(booking);
    }

    @Override
    public void cancel(int id) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setPaymentStatus(PaymentStatus.CANCELLED);
        bookingJpaRepository.save(booking);
    }

    @Override
    public void delete(int id) {
        bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        bookingJpaRepository.deleteById(id);
    }

    @Override
    public Booking updatePayment(int id, PaymentStatus paymentStatus) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setPaymentStatus(paymentStatus);
        return bookingJpaRepository.save(booking);
    }

    @Override
    public Booking applyPromocode(int bookingId, String promocodeName) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        try {
            Promocode promo = promocodeQueryUseCase.getByName(promocodeName);
            if (!promocodeQueryUseCase.isValid(promo.getName(), LocalDate.now())) {
                throw new IllegalArgumentException("promocode inconnu ou dépassé");
            }

            booking.setIdPromoCode(promo.getId());
            booking.setPromocodeName(promo.getName());
            return bookingJpaRepository.save(booking);

        } catch (com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException e) {
            throw new IllegalArgumentException("promocode inconnu ou dépassé");
        }
    }

    @Override
    public Booking addOption(int bookingId, OptionBooking optionBooking) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        LocalDate today = LocalDate.now();
        optionBooking.setAddedDate(today);

        List<OptionBooking> existingOptions = optionBookingJpaRepository.findByBookingId(bookingId);
        validateOptionFrequency(optionBooking, existingOptions, today);

        OptionBooking savedOption = optionBookingJpaRepository.save(bookingId, optionBooking);
        long nights = ChronoUnit.DAYS.between(booking.getBeginDate(), booking.getEndDate());
        booking.setBookingPrice(booking.getBookingPrice() + calculateOptionCost(savedOption, nights, booking.getPersonCount()));
        bookingJpaRepository.save(booking);
        return getById(bookingId);
    }

    @Override
    public Booking removeOption(int bookingId, int optionBookingId) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        OptionBooking optionBooking = optionBookingJpaRepository.findById(optionBookingId)
                .orElseThrow(() -> new OptionBookingNotFoundException(optionBookingId));
        long nights = ChronoUnit.DAYS.between(booking.getBeginDate(), booking.getEndDate());
        booking.setBookingPrice(booking.getBookingPrice() - calculateOptionCost(optionBooking, nights, booking.getPersonCount()));
        optionBookingJpaRepository.deleteById(optionBookingId);
        bookingJpaRepository.save(booking);
        return getById(bookingId);
    }

    @Override
    public Booking getById(int id) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return enrichWithOptions(booking);
    }

    @Override
    public List<Booking> getByClient(int clientId) {
        return bookingJpaRepository.findByIdClient(clientId).stream()
                .map(this::enrichWithOptions)
                .toList();
    }

    @Override
    public List<Booking> getAll() {
        return bookingJpaRepository.findAll().stream()
                .map(this::enrichWithOptions)
                .toList();
    }

    @Override
    public List<Booking> getActiveOnDate(LocalDate date) {
        return bookingJpaRepository.findActiveOnDate(date).stream()
                .map(this::enrichWithOptions)
                .map(this::enrichWithClientName)
                .toList();
    }

    private Booking enrichWithClientName(Booking booking) {
        try {
            Client client = clientQueryUseCase.getById(booking.getIdClient());
            User user = userQueryUseCase.getById(client.getIdUser());
            booking.setClientName(user.getNameUser() + " " + user.getSurnameUser());
        } catch (Exception ignored) {}
        return booking;
    }

    @Override
    public List<RoomTypeAvailability> getAvailabilityByPeriod(LocalDate beginDate, LocalDate endDate) {
        List<RoomType> allTypes = roomTypeQueryUseCase.getAll();
        List<Room> allRooms = roomRepositoryPort.findAll();
        List<Integer> bookedRoomIds = bookingJpaRepository.findBookedRoomIdsByPeriod(beginDate, endDate);

        return allTypes.stream().map(type -> {
            List<Room> roomsOfType = allRooms.stream()
                    .filter(r -> r.getRoomType().getIdType() == type.getIdType())
                    .toList();
            int total = roomsOfType.size();
            int booked = (int) roomsOfType.stream()
                    .filter(r -> bookedRoomIds.contains(r.getIdRoom()))
                    .count();
            return new RoomTypeAvailability(type, total, total - booked);
        }).toList();
    }

    @Override
    public int getCalculatedPrice(int bookingId) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        return booking.getBookingPrice();
    }

    private Booking enrichWithOptions(Booking booking) {
        booking.setOptionBookings(optionBookingJpaRepository.findByBookingId(booking.getId()));
        return booking;
    }

    private List<OptionBooking> saveOptionBookings(int bookingId, List<OptionBooking> optionBookings) {
        if (optionBookings == null) return List.of();
        List<OptionBooking> saved = new ArrayList<>();
        for (OptionBooking ob : optionBookings) {
            ob.setAddedDate(LocalDate.now());
            saved.add(optionBookingJpaRepository.save(bookingId, ob));
        }
        return saved;
    }

    private int computeOptionsTotalFromCatalog(List<OptionBooking> optionBookings, long nights, int personCount) {
        if (optionBookings == null) return 0;
        return optionBookings.stream().mapToInt(ob -> {
            List<Option> options = optionQueryUseCase.getByName(ob.getNameOption());
            if (options.isEmpty()) return 0;
            Option opt = options.getFirst();
            OptionBooking enriched = new OptionBooking(null, opt.getPriceOption(), ob.getNameOption(), opt.getPriceMode(), ob.getOptionQuantity(), null);
            return calculateOptionCost(enriched, nights, personCount);
        }).sum();
    }

    private int calculateOptionCost(OptionBooking option, long nights, int personCount) {
        int price = option.getPriceOption() != null ? option.getPriceOption() : 0;
        int qty = option.getOptionQuantity();
        if (option.getPriceMode() == null) return price * qty;
        return switch (option.getPriceMode()) {
            case ONE_TIME -> price * qty;
            case PER_NIGHT -> (int) (price * nights * qty);
            case PER_PERSON_PER_NIGHT -> (int) (price * nights * personCount * qty);
            case PER_WEEK -> (int) (Math.ceil((double) nights / 7) * price * qty);
        };
    }

    private void validateOptionFrequency(OptionBooking optionBooking, List<OptionBooking> existingOptions, LocalDate today) {
        List<OptionBooking> sameOption = existingOptions.stream()
                .filter(o -> o.getNameOption().equals(optionBooking.getNameOption()))
                .toList();

        if (sameOption.isEmpty()) return;

        PriceMode priceMode = sameOption.getFirst().getPriceMode();
        if (priceMode == null) return;

        switch (priceMode) {
            case PER_NIGHT, PER_PERSON_PER_NIGHT -> {
                boolean alreadyToday = sameOption.stream()
                        .anyMatch(o -> o.getAddedDate().equals(today));
                if (alreadyToday) {
                    throw new IllegalArgumentException("Option '" + optionBooking.getNameOption() + "' has already been added today");
                }
            }
            case PER_WEEK -> {
                boolean withinLastWeek = sameOption.stream()
                        .anyMatch(o -> o.getAddedDate().isAfter(today.minusDays(7)));
                if (withinLastWeek) {
                    throw new IllegalArgumentException("Option '" + optionBooking.getNameOption() + "' has already been added within the last 7 days");
                }
            }
            default -> { }
        }
    }
}