package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "option_room_type", indexes = {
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
}