package com.pockettrack.service;

import com.pockettrack.dto.request.IncomeRequest;
import com.pockettrack.dto.response.IncomeResponse;
import com.pockettrack.dto.response.PageResponse;
import com.pockettrack.exception.ResourceNotFoundException;
import com.pockettrack.model.Income;
import com.pockettrack.model.User;
import com.pockettrack.repository.IncomeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncomeServiceTest {

    @Mock IncomeRepository incomeRepository;
    @Mock UserService      userService;

    @InjectMocks IncomeService incomeService;

    private User        user;
    private Income      income;
    private IncomeRequest request;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).name("Alice").email("alice@example.com").build();

        income = Income.builder()
                .id(10L)
                .amount(new BigDecimal("3000.00"))
                .description("Monthly salary")
                .category("Salary")
                .date(LocalDate.of(2024, 1, 31))
                .user(user)
                .build();

        request = new IncomeRequest();
        request.setAmount(new BigDecimal("3000.00"));
        request.setDescription("Monthly salary");
        request.setCategory("Salary");
        request.setDate(LocalDate.of(2024, 1, 31));
    }

    @Test
    @DisplayName("create: valid request → saves and returns IncomeResponse")
    void create_success() {
        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.save(any(Income.class))).thenReturn(income);

        IncomeResponse response = incomeService.create(request, "alice@example.com");

        assertThat(response.getAmount()).isEqualByComparingTo("3000.00");
        assertThat(response.getDescription()).isEqualTo("Monthly salary");
        assertThat(response.getCategory()).isEqualTo("Salary");
        verify(incomeRepository).save(any(Income.class));
    }

    @Test
    @DisplayName("getById: own record → returns IncomeResponse")
    void getById_ownRecord() {
        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(income));

        IncomeResponse response = incomeService.getById(10L, "alice@example.com");

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getById: not found → throws ResourceNotFoundException")
    void getById_notFound() {
        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> incomeService.getById(99L, "alice@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getAll: returns paginated result")
    void getAll_paginated() {
        Page<Income> page = new PageImpl<>(List.of(income),
                PageRequest.of(0, 10, Sort.by("date").descending()), 1);
        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.findByUserIdOrderByDateDesc(eq(1L), any(Pageable.class)))
                .thenReturn(page);

        PageResponse<IncomeResponse> result =
                incomeService.getAll("alice@example.com", 0, 10);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("update: own record → updates fields and returns updated response")
    void update_success() {
        IncomeRequest updateRequest = new IncomeRequest();
        updateRequest.setAmount(new BigDecimal("3500.00"));
        updateRequest.setDescription("Updated salary");
        updateRequest.setCategory("Salary");
        updateRequest.setDate(LocalDate.of(2024, 2, 29));

        Income updated = Income.builder()
                .id(10L)
                .amount(new BigDecimal("3500.00"))
                .description("Updated salary")
                .category("Salary")
                .date(LocalDate.of(2024, 2, 29))
                .user(user)
                .build();

        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(income));
        when(incomeRepository.save(any(Income.class))).thenReturn(updated);

        IncomeResponse response = incomeService.update(10L, updateRequest, "alice@example.com");

        assertThat(response.getAmount()).isEqualByComparingTo("3500.00");
        assertThat(response.getDescription()).isEqualTo("Updated salary");
    }

    @Test
    @DisplayName("delete: own record → calls repository delete")
    void delete_success() {
        when(userService.getByEmail("alice@example.com")).thenReturn(user);
        when(incomeRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(income));

        incomeService.delete(10L, "alice@example.com");

        verify(incomeRepository).delete(income);
    }
}
