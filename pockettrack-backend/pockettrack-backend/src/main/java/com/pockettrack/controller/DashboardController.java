package com.pockettrack.controller;

import com.pockettrack.dto.response.DashboardResponse;
import com.pockettrack.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/dashboard/summary
     * Returns total income, total expense, balance,
     * category breakdowns, and last-6-month trends.
     */
    @GetMapping("/summary")
    public ResponseEntity<DashboardResponse> getSummary(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                dashboardService.getSummary(userDetails.getUsername()));
    }
}
