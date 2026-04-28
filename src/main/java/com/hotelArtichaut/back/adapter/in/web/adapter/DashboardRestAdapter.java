package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.dashboard.DashboardKpiResponse;
import com.hotelArtichaut.back.domain.model.DashboardKpi;
import com.hotelArtichaut.back.domain.port.in.dashboard.DashboardQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardRestAdapter {

    private final DashboardQueryUseCase dashboardQueryUseCase;

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<DashboardKpiResponse> getKpi() {
        DashboardKpi kpi = dashboardQueryUseCase.getKpi(LocalDate.now());
        return ResponseEntity.ok(toResponse(kpi));
    }

    private DashboardKpiResponse toResponse(DashboardKpi kpi) {
        return new DashboardKpiResponse(
                kpi.getDate(),
                kpi.getTotalRooms(),
                kpi.getOccupiedRooms(),
                kpi.getFreeRooms(),
                kpi.getOccupancyRate(),
                kpi.getDailyRevenue()
        );
    }
}