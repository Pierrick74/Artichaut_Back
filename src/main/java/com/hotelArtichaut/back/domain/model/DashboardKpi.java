package com.hotelArtichaut.back.domain.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardKpi {
    private LocalDate date;
    private int totalRooms;
    private int occupiedRooms;
    private int freeRooms;
    private double occupancyRate;
    private int dailyRevenue;
}