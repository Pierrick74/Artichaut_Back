package com.hotelArtichaut.back.adapter.out.persistence.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "booking", indexes = {
    @Index(name = "idx_booking_room_dates", columnList = "idRoom, beginDate, endDate"),
    @Index(name = "idx_booking_client", columnList = "idClient")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private int idClient;

    @ManyToOne
    @JoinColumn(name = "idRoom", nullable = false)
    private RoomJpaEntity room;

    @Column(nullable = false)
    private LocalDate beginDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private int personCount;

    @Column(nullable = false)
    private int bookingPrice;

    @Column(nullable = false)
    private boolean isPayed;

    @Column(nullable = false)
    private boolean isPro;

    @ManyToOne
    @JoinColumn(name = "id_promo_code", nullable = true)
    private PromocodeJpaEntity promocode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private com.hotelArtichaut.back.domain.model.PaymentStatus paymentStatus;

    private String payementToken;
}