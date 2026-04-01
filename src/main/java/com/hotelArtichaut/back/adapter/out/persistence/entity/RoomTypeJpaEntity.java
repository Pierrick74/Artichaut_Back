package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;


@Entity
@Table(name = "room_type", indexes = {
    @Index(name = "idx_room_type_name", columnList = "typeName")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class RoomTypeJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type")
    private int idType;

    @Column(nullable = false, unique = true)
    private String typeName;

    @Column(nullable = false)
    private int priceRoom;

    @Column(nullable = false)
    private int capacityRoom;

    @Column(nullable = false)
    private int sizeRoom;

    @Column
    private String imageUrl;

    @OneToMany(mappedBy = "roomType", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<OptionRoomTypeJpaEntity> optionRoomTypes;
}




