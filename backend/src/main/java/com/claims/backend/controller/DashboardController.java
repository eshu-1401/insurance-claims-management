
package com.claims.backend.controller;

import com.claims.backend.dto.DashboardResponse;
import com.claims.backend.service.DashboardService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/officer/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard(
            Principal principal) {

        return dashboardService.getDashboard(
                principal.getName());
    }
}
