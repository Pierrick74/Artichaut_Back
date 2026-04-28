package com.hotelArtichaut.back.domain.service;

import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.domain.model.Booking;
import com.hotelArtichaut.back.domain.model.DashboardKpi;
import com.hotelArtichaut.back.domain.model.PaymentStatus;
import com.hotelArtichaut.back.domain.model.Room;
import com.hotelArtichaut.back.domain.port.in.dashboard.DashboardQueryUseCase;
import com.hotelArtichaut.back.domain.port.out.RoomRepositoryPort;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardDomainService implements DashboardQueryUseCase {

    private final BookingJpaRepository bookingJpaRepository;
    private final RoomRepositoryPort roomRepositoryPort;

    public DashboardDomainService(BookingJpaRepository bookingJpaRepository,
                                  RoomRepositoryPort roomRepositoryPort) {
        this.bookingJpaRepository = bookingJpaRepository;
        this.roomRepositoryPort = roomRepositoryPort;
    }

    @Override
    public DashboardKpi getKpi(LocalDate date) {
        List<Room> rooms = roomRepositoryPort.findAll();

        int totalRooms = (int) rooms.stream()
                .filter(Room::isAvailable)
                .count();

        Map<Integer, Integer> roomDailyPrice = rooms.stream()
                .filter(r -> r.getRoomType() != null)
                .collect(Collectors.toMap(Room::getIdRoom, r -> r.getRoomType().getPriceRoom()));

        List<Booking> activeBookings = bookingJpaRepository.findActiveOnDate(date);

        int occupiedRooms = (int) activeBookings.stream()
                .map(Booking::getIdRoom)
                .distinct()
                .count();

        int freeRooms = Math.max(0, totalRooms - occupiedRooms);
        double occupancyRate = totalRooms == 0
                ? 0d
                : Math.round((occupiedRooms * 10000d) / totalRooms) / 100d;

        int dailyRevenue = activeBookings.stream()
                .filter(b -> b.getPaymentStatus() != PaymentStatus.CANCELLED
                        && b.getPaymentStatus() != PaymentStatus.REFUNDED)
                .mapToInt(b -> dailyRevenueShare(b, roomDailyPrice))
                .sum();

        return DashboardKpi.builder()
                .date(date)
                .totalRooms(totalRooms)
                .occupiedRooms(occupiedRooms)
                .freeRooms(freeRooms)
                .occupancyRate(occupancyRate)
                .dailyRevenue(dailyRevenue)
                .build();
    }

    private int dailyRevenueShare(Booking booking, Map<Integer, Integer> roomDailyPrice) {
        long nights = Math.max(1, ChronoUnit.DAYS.between(booking.getBeginDate(), booking.getEndDate()));
        int total = booking.getBookingPrice();
        if (total <= 0) {
            Integer daily = roomDailyPrice.get(booking.getIdRoom());
            return daily != null ? daily : 0;
        }
        return (int) Math.round(total / (double) nights);
    }
}