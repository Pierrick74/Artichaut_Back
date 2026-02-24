package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingJpaRepository;
import com.hotelArtichaut.back.domain.exception.BookingNotFoundException;
import com.hotelArtichaut.back.domain.exception.OptionBookingNotFoundException;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.OptionBooking;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.model.Promocode;
import com.hotelArtichaut.back.domain.port.in.booking.BookingCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.booking.BookingQueryUseCase;
import com.hotelArtichaut.back.domain.port.in.promocode.PromocodeQueryUseCase;

import java.time.LocalDate;
import java.util.List;

public class BookingDomainService implements BookingCommandUseCase, BookingQueryUseCase {

    private final BookingJpaRepository bookingJpaRepository;
    private final OptionBookingJpaRepository optionBookingJpaRepository;
    private final PromocodeQueryUseCase promocodeQueryUseCase;

    public BookingDomainService(BookingJpaRepository bookingJpaRepository, OptionBookingJpaRepository optionBookingJpaRepository, PromocodeQueryUseCase promocodeQueryUseCase) {
        this.bookingJpaRepository = bookingJpaRepository;
        this.optionBookingJpaRepository = optionBookingJpaRepository;
        this.promocodeQueryUseCase = promocodeQueryUseCase;
    }

    @Override
    public Booking create(Booking booking) {
        List<Booking> existingBookings = bookingJpaRepository.findAll();

        boolean roomConflict = existingBookings.stream().anyMatch(b ->
                b.getIdRoom() == booking.getIdRoom() &&
                b.getBeginDate().equals(booking.getBeginDate()) &&
                b.getEndDate().equals(booking.getEndDate())
        );
        if (roomConflict) {
            throw new IllegalArgumentException("réservation déjà présente pour cette chambre");
        }

        boolean clientConflict = existingBookings.stream().anyMatch(b ->
                b.getIdClient() == booking.getIdClient() &&
                b.getBeginDate().equals(booking.getBeginDate()) &&
                b.getEndDate().equals(booking.getEndDate())
        );
        if (clientConflict) {
            throw new IllegalArgumentException("réservation déjà présente pour ce client");
        }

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

        booking.setPaymentStatus(PaymentStatus.PENDING);
        Booking saved = bookingJpaRepository.save(booking);
        saveOptionBookings(saved.getId(), booking.getOptionBookings());
        return getById(saved.getId());
    }

    @Override
    public Booking update(int id, Booking booking) {
        //TODO check room still available if room change
        Booking existing = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setId(id);
        booking.setPaymentStatus(existing.getPaymentStatus());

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
            booking.setIdPromoCode(promo.getId());
            booking.setPromocodeName(promo.getName());
            return bookingJpaRepository.save(booking);

        } catch (com.hotelArtichaut.back.domain.exception.PromocodeNotFoundException e) {
            throw new IllegalArgumentException("promocode inconnu ou dépassé");
        }
    }

    @Override
    public Booking addOption(int bookingId, OptionBooking optionBooking) {
        bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        LocalDate today = LocalDate.now();
        optionBooking.setAddedDate(today);

        List<OptionBooking> existingOptions = optionBookingJpaRepository.findByBookingId(bookingId);
        validateOptionFrequency(optionBooking, existingOptions, today);

        optionBookingJpaRepository.save(bookingId, optionBooking);
        return getById(bookingId);
    }

    @Override
    public Booking removeOption(int bookingId, int optionBookingId) {
        bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        optionBookingJpaRepository.findById(optionBookingId)
                .orElseThrow(() -> new OptionBookingNotFoundException(optionBookingId));
        optionBookingJpaRepository.deleteById(optionBookingId);
        return getById(bookingId);
    }

    @Override
    public Booking getById(int id) {
        Booking booking = bookingJpaRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return enrichWithOptions(booking);
    }

    //TODO ajouter la logique de verification client quand le service ok
    @Override
    public List<Booking> getByClient(int clientId) {
        return bookingJpaRepository.findAll().stream()
                .filter(b -> b.getIdClient() == clientId)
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
    public int getCalculatedPrice(int bookingId) {
        Booking booking = bookingJpaRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        int basePrice = booking.getBookingPrice();

        if (booking.getIdPromoCode() == 0) {
            return basePrice;
        }

        Promocode promocode = promocodeQueryUseCase.getById(booking.getIdPromoCode());
        return Math.round(basePrice * (1 - promocode.getReduction() / 100));
    }

    private Booking enrichWithOptions(Booking booking) {
        booking.setOptionBookings(optionBookingJpaRepository.findByBookingId(booking.getId()));
        return booking;
    }

    private void saveOptionBookings(int bookingId, List<OptionBooking> optionBookings) {
        if (optionBookings == null) return;
        for (OptionBooking ob : optionBookings) {
            ob.setAddedDate(LocalDate.now());
            optionBookingJpaRepository.save(bookingId, ob);
        }
    }

    private void validateOptionFrequency(OptionBooking optionBooking, List<OptionBooking> existingOptions, LocalDate today) {
        List<OptionBooking> sameOption = existingOptions.stream()
                .filter(o -> o.getNameOption().equals(optionBooking.getNameOption()))
                .toList();

        if (sameOption.isEmpty()) return;

        String priceMode = sameOption.get(0).getPriceMode();

        switch (priceMode) {
            case "PER_NIGHT", "PER_PERSON_PER_NIGHT" -> {
                boolean alreadyToday = sameOption.stream()
                        .anyMatch(o -> o.getAddedDate().equals(today));
                if (alreadyToday) {
                    throw new IllegalArgumentException("Option '" + optionBooking.getNameOption() + "' has already been added today");
                }
            }
            case "PER_WEEK" -> {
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