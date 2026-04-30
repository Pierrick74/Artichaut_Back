package com.hotelArtichaut.back.infrastructure.config;

import com.hotelArtichaut.back.domain.port.out.UserRepositoryPort;

import com.hotelArtichaut.back.adapter.out.persistence.OptionRoomTypeJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.RoomJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.RoomTypeJpaAdapter;
import com.hotelArtichaut.back.adapter.out.persistence.repository.booking.BookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.promocode.PromocodeJpaRepository;

import com.hotelArtichaut.back.adapter.out.persistence.repository.news.NewsJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionBookingJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.option.OptionJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.review.ReviewJpaRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.landing.LandingContentJpaRepository;
import com.hotelArtichaut.back.domain.port.out.RoomRepositoryPort;


import com.hotelArtichaut.back.domain.service.*;

import com.hotelArtichaut.back.domain.service.BookingDomainService;
import com.hotelArtichaut.back.domain.service.NewsDomainService;
import com.hotelArtichaut.back.domain.service.OptionDomainService;
import com.hotelArtichaut.back.domain.service.PromocodeDomainService;
import com.hotelArtichaut.back.domain.service.UserDomainService;
import com.hotelArtichaut.back.domain.service.PaymentDomainService;
import com.hotelArtichaut.back.domain.port.out.PaymentGatewayPort;
import com.hotelArtichaut.back.domain.port.in.payment.PaymentUseCase;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BookingDomainService bookingDomainService(BookingJpaRepository bookingJpaRepository,
                                                     OptionBookingJpaRepository optionBookingJpaRepository,
                                                     OptionDomainService optionDomainService,
                                                     PromocodeDomainService promocodeDomainService,
                                                     RoomTypeDomainService roomTypeDomainService,
                                                     RoomRepositoryPort roomRepositoryPort,
                                                     ClientDomainService clientDomainService,
                                                     UserDomainService userDomainService) {
        return new BookingDomainService(bookingJpaRepository, optionBookingJpaRepository, optionDomainService, promocodeDomainService, roomTypeDomainService, roomRepositoryPort, clientDomainService, clientDomainService, userDomainService);
    }

    @Bean
    public PromocodeDomainService promocodeDomainService(PromocodeJpaRepository promocodeJpaRepository) {
        return new PromocodeDomainService(promocodeJpaRepository);
    }

    @Bean
    public RoomTypeDomainService roomTypeDomainService(RoomTypeJpaAdapter roomTypeJpaRepository,
                                                       OptionRoomTypeJpaAdapter optionRoomTypeJpaAdapter,
                                                       OptionJpaRepository optionJpaRepository) {
        return new RoomTypeDomainService(roomTypeJpaRepository, optionRoomTypeJpaAdapter, optionJpaRepository);
    }

    @Bean
    public RoomDomainService roomDomainService(RoomJpaAdapter roomJpaRepository) {
        return new RoomDomainService(roomJpaRepository);}

    @Bean
    public UserDomainService userDomainService(UserRepositoryPort userRepositoryPort) {
        return new UserDomainService(userRepositoryPort);
    }

    @Bean
    public OptionDomainService optionDomainService(OptionJpaRepository optionJpaRepository) {
        return new OptionDomainService(optionJpaRepository);
    }

    @Bean
    public OptionRoomTypeDomainService optionRoomTypeDomainService(OptionRoomTypeJpaAdapter optionRoomTypeJpaAdapter,
                                                                    RoomTypeJpaAdapter roomTypeJpaAdapter,
                                                                    OptionJpaRepository optionJpaRepository) {
        return new OptionRoomTypeDomainService(optionRoomTypeJpaAdapter, roomTypeJpaAdapter, optionJpaRepository);
    }

    @Bean
    public NewsDomainService newsDomainService(NewsJpaRepository newsJpaRepository) {
        return new NewsDomainService(newsJpaRepository);
    }

    @Bean
    public ReviewDomainService reviewDomainService(ReviewJpaRepository reviewJpaRepository) {
        return new ReviewDomainService(reviewJpaRepository);
    }

    @Bean
    public LandingContentDomainService landingContentDomainService(LandingContentJpaRepository landingContentJpaRepository) {
        return new LandingContentDomainService(landingContentJpaRepository);
    }

    @Bean
    public PaymentUseCase paymentUseCase(PaymentGatewayPort paymentGatewayPort) {
        return new PaymentDomainService(paymentGatewayPort);
    }

    @Bean
    public DashboardDomainService dashboardDomainService(BookingJpaRepository bookingJpaRepository,
                                                         RoomRepositoryPort roomRepositoryPort) {
        return new DashboardDomainService(bookingJpaRepository, roomRepositoryPort);
    }
}