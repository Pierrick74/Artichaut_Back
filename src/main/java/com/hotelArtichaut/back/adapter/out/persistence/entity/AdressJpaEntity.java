package com.hotelArtichaut.back.adapter.out.persistence.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "adress")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdressJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idAdress;

    @Column(nullable = false)
    private String zipCode;

    @Column(nullable = false)
    private String streetName;

    @Column(nullable = false)
    private String cityName;

    @Column(nullable = false)
    private String countryName;

}
