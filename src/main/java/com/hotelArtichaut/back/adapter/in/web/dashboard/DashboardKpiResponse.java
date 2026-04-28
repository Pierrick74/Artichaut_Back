package com.hotelArtichaut.back.adapter.in.web.dashboard;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardKpiResponse {
    private LocalDate date;
    private int totalRooms;
    private int occupiedRooms;
    private int freeRooms;
    private double occupancyRate;
    private int dailyRevenue;
}