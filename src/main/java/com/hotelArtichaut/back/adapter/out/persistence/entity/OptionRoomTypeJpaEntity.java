package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "option_room_type",
    uniqueConstraints = @UniqueConstraint(name = "uk_type_option", columnNames = {"id_type", "id_option"}),
    indexes = {
        @Index(name = "idx_option_room_type_type_option", columnList = "id_type, id_option"),
        @Index(name = "idx_option_room_type_option", columnList = "id_option")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionRoomTypeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "id_type", nullable = false)
    private int idType;

    @Column(name = "id_option", nullable = false)
    private int idOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_type", insertable = false, updatable = false)
    private RoomTypeJpaEntity roomType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_option", insertable = false, updatable = false)
    private OptionJpaEntity option;
}