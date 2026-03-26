package com.hotelArtichaut.back.adapter.in.web.adress;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Adress {

    private String zipCode;

    private String streetName;

    private String cityName;

    private String countryName;

}
