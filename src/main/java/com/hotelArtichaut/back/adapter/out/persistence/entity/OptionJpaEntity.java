package com.hotelArtichaut.back.adapter.out.persistence.entity;

import com.hotelArtichaut.back.domain.model.PriceMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Index;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "`option`", indexes = {
    @Index(name = "idx_option_name", columnList = "nameOption")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private int priceOption;

    @Column(nullable = false)
    private String nameOption;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PriceMode priceMode;
}