package com.hotelArtichaut.back.adapter.out.persistence.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Index;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "option_booking", indexes = {
    @Index(name = "idx_option_booking_booking", columnList = "id_booking")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionBookingJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "id_booking", nullable = false)
    private BookingJpaEntity booking;

    @ManyToOne
    @JoinColumn(name = "id_option", nullable = false)
    private OptionJpaEntity option;

    @Column(nullable = false)
    private int optionQuantity;

    @Column(nullable = false)
    private LocalDate addedDate;
}