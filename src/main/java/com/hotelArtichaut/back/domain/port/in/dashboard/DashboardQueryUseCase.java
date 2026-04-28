package com.hotelArtichaut.back.domain.port.in.dashboard;

import com.hotelArtichaut.back.domain.model.DashboardKpi;

import java.time.LocalDate;

public interface DashboardQueryUseCase {
    DashboardKpi getKpi(LocalDate date);
}