package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.adapter.out.persistence.repository.user.UserJpaRepository;

import com.hotelArtichaut.back.adapter.out.persistence.OptionRoomTypeJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.RoomJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.RoomTypeJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeJpaRepository;

import com.hotelArtichaut.back.adapter.out.persistence.repository.UserJpaRepository;

import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeJpaRepository;

import com.hotelArtichaut.back.domain.service.*;

import com.hotelArtichaut.back.domain.service.BookingDomainService;
import com.hotelArtichaut.back.domain.service.NewsDomainService;
import com.hotelArtichaut.back.domain.service.OptionDomainService;
import com.hotelArtichaut.back.domain.service.PromocodeDomainService;
import com.hotelArtichaut.back.domain.service.UserDomainService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BookingDomainService bookingDomainService(BookingJpaRepository bookingJpaRepository, OptionBookingJpaRepository optionBookingJpaRepository, PromocodeDomainService promocodeDomainService) {
        return new BookingDomainService(bookingJpaRepository, optionBookingJpaRepository, promocodeDomainService);
    }

    @Bean
    public PromocodeDomainService promocodeDomainService(PromocodeJpaRepository promocodeJpaRepository) {
        return new PromocodeDomainService(promocodeJpaRepository);
    }

    @Bean

    public RoomTypeDomainService roomTypeDomainService(RoomTypeJpaAdapter roomTypeJpaAdapter) {
        return new RoomTypeDomainService(roomTypeJpaAdapter);
    }

    @Bean
    public RoomDomainService roomDomainService(RoomJpaAdapter roomJpaAdapter) {
        return new RoomDomainService(roomJpaAdapter);}

    @Bean
    public UserDomainService userDomainService(UserJpaRepository userJpaRepository)
    {
        return new UserDomainService(userJpaRepository);

    }

    @Bean
    public OptionDomainService optionDomainService(OptionJpaRepository optionJpaRepository) {
        return new OptionDomainService(optionJpaRepository);
    }

    @Bean
    public OptionRoomTypeDomainService optionRoomTypeDomainService(OptionRoomTypeJpaAdapter optionRoomTypeJpaAdapter) {
        return new OptionRoomTypeDomainService(optionRoomTypeJpaAdapter);
    }

    @Bean
    public NewsDomainService newsDomainService(NewsJpaRepository newsJpaRepository) {
        return new NewsDomainService(newsJpaRepository);



    }
}