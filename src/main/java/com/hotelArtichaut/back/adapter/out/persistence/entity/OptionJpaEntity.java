package com.hotelArtichaut.back.adapter.out.persistence.entity;

import com.hotelArtichaut.back.domain.model.PriceMode;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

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

    @Column
    private String description;

    @Column
    private String imageUrl;

    @OneToMany(mappedBy = "option", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<OptionRoomTypeJpaEntity> optionRoomTypes;
}