package com.pockettrack.controller;

import com.pockettrack.dto.request.IncomeRequest;
import com.pockettrack.dto.response.IncomeResponse;
import com.pockettrack.dto.response.PageResponse;
import com.pockettrack.service.IncomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/incomes")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    /** POST /api/incomes */
    @PostMapping
    public ResponseEntity<IncomeResponse> create(
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.create(request, userDetails.getUsername()));
    }

    /** GET /api/incomes/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(incomeService.getById(id, userDetails.getUsername()));
    }

    /**
     * GET /api/incomes?page=0&size=10
     * GET /api/incomes?from=2024-01-01&to=2024-12-31&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<PageResponse<IncomeResponse>> getAll(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        String email = userDetails.getUsername();

        if (from != null && to != null) {
            return ResponseEntity.ok(incomeService.getByDateRange(email, from, to, page, size));
        }
        return ResponseEntity.ok(incomeService.getAll(email, page, size));
    }

    /** PUT /api/incomes/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(incomeService.update(id, request, userDetails.getUsername()));
    }

    /** DELETE /api/incomes/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        incomeService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
