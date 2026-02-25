package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.UserJpaRepository;
import com.hotelArtichaut.back.domain.service.BookingDomainService;
import com.hotelArtichaut.back.domain.service.PromocodeDomainService;
import com.hotelArtichaut.back.domain.service.UserDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BookingDomainService bookingDomainService(BookingJpaRepository bookingJpaRepository, PromocodeDomainService promocodeDomainService) {
        return new BookingDomainService(bookingJpaRepository, promocodeDomainService);
    }

    @Bean
    public PromocodeDomainService promocodeDomainService(PromocodeJpaRepository promocodeJpaRepository) {
        return new PromocodeDomainService(promocodeJpaRepository);
    }

    @Bean
    public UserDomainService userDomainService(UserJpaRepository userJpaRepository)
    {
        return new UserDomainService(userJpaRepository);
    }
}