package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.domain.service.BookingDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BookingDomainService bookingDomainService(BookingJpaRepository bookingJpaRepository) {
        return new BookingDomainService(bookingJpaRepository);
    }
}