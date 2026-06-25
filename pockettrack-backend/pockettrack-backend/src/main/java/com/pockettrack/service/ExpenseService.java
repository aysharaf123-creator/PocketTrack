package com.pockettrack.service;

import com.pockettrack.dto.request.ExpenseRequest;
import com.pockettrack.dto.response.ExpenseResponse;
import com.pockettrack.dto.response.PageResponse;
import com.pockettrack.exception.ResourceNotFoundException;
import com.pockettrack.model.Expense;
import com.pockettrack.model.User;
import com.pockettrack.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserService       userService;

    // ── Create ───────────────────────────────────────────────

    @Transactional
    public ExpenseResponse create(ExpenseRequest request, String email) {
        User user = userService.getByEmail(email);

        Expense expense = Expense.builder()
                .amount(request.getAmount())
                .description(request.getDescription())
                .category(request.getCategory())
                .date(request.getDate())
                .user(user)
                .build();

        expense = expenseRepository.save(expense);
        log.info("Expense created: id={} user={}", expense.getId(), email);
        return ExpenseResponse.from(expense);
    }

    // ── Read ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public ExpenseResponse getById(Long id, String email) {
        User    user    = userService.getByEmail(email);
        Expense expense = expenseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
        return ExpenseResponse.from(expense);
    }

    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> getAll(String email, int page, int size) {
        User     user     = userService.getByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<ExpenseResponse> result = expenseRepository
                .findByUserIdOrderByDateDesc(user.getId(), pageable)
                .map(ExpenseResponse::from);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> getByDateRange(
            String email, LocalDate from, LocalDate to, int page, int size) {

        User     user     = userService.getByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<ExpenseResponse> result = expenseRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(user.getId(), from, to, pageable)
                .map(ExpenseResponse::from);
        return PageResponse.from(result);
    }

    // ── Update ───────────────────────────────────────────────

    @Transactional
    public ExpenseResponse update(Long id, ExpenseRequest request, String email) {
        User    user    = userService.getByEmail(email);
        Expense expense = expenseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));

        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setCategory(request.getCategory());
        expense.setDate(request.getDate());

        expense = expenseRepository.save(expense);
        log.info("Expense updated: id={} user={}", id, email);
        return ExpenseResponse.from(expense);
    }

    // ── Delete ───────────────────────────────────────────────

    @Transactional
    public void delete(Long id, String email) {
        User    user    = userService.getByEmail(email);
        Expense expense = expenseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
        expenseRepository.delete(expense);
        log.info("Expense deleted: id={} user={}", id, email);
    }
}
