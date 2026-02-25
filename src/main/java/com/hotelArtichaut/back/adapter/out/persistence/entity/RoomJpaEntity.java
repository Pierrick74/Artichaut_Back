package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "room")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_room")
    private int idRoom;

    @Column(nullable = false)
    private int roomNumber;

    @Column(name = "id_type", nullable = false)
    private int idType;

    @Column(nullable = false)
    private boolean isAvailable;
}
