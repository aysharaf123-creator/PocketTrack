package com.pockettrack.controller;

import com.pockettrack.dto.request.ExpenseRequest;
import com.pockettrack.dto.response.ExpenseResponse;
import com.pockettrack.dto.response.PageResponse;
import com.pockettrack.service.ExpenseService;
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
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    /** POST /api/expenses */
    @PostMapping
    public ResponseEntity<ExpenseResponse> create(
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.create(request, userDetails.getUsername()));
    }

    /** GET /api/expenses/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(expenseService.getById(id, userDetails.getUsername()));
    }

    /**
     * GET /api/expenses?page=0&size=10
     * GET /api/expenses?from=2024-01-01&to=2024-12-31&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<PageResponse<ExpenseResponse>> getAll(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        String email = userDetails.getUsername();

        if (from != null && to != null) {
            return ResponseEntity.ok(expenseService.getByDateRange(email, from, to, page, size));
        }
        return ResponseEntity.ok(expenseService.getAll(email, page, size));
    }

    /** PUT /api/expenses/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(expenseService.update(id, request, userDetails.getUsername()));
    }

    /** DELETE /api/expenses/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        expenseService.delete(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
