package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hotel_user")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idUser;

    @Column(nullable = false)
    private String nameUser;

    @Column(nullable = false)
    private String surnameUser;

    @Column(nullable = false, unique = true)
    private String emailUser;

    @Column(nullable = false)
    private String passwordUser;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private com.hotelArtichaut.back.domain.model.UserRole UserRole;

    @OneToOne(mappedBy = "user", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private ClientJpaEntity client;


}
