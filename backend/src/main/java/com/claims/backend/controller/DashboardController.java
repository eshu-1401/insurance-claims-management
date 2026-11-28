
package com.claims.backend.controller;

import com.claims.backend.dto.DashboardResponse;
import com.claims.backend.service.DashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/officer/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    private static final String DEMO_OFFICER =
            "officer@example.com";

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard() {

        return dashboardService.getDashboard(DEMO_OFFICER);
    }
}
