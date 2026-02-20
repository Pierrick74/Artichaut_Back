package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.adapter.out.persistence.repository.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.OptionBookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.OptionJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.PromocodeJpaRepository;
import com.hotelArtichaut.back.domain.service.BookingDomainService;
import com.hotelArtichaut.back.domain.service.OptionDomainService;
import com.hotelArtichaut.back.domain.service.PromocodeDomainService;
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
    public OptionDomainService optionDomainService(OptionJpaRepository optionJpaRepository) {
        return new OptionDomainService(optionJpaRepository);
    }
}