package com.pockettrack.service;

import com.pockettrack.dto.request.IncomeRequest;
import com.pockettrack.dto.response.IncomeResponse;
import com.pockettrack.dto.response.PageResponse;
import com.pockettrack.exception.ResourceNotFoundException;
import com.pockettrack.exception.UnauthorizedException;
import com.pockettrack.model.Income;
import com.pockettrack.model.User;
import com.pockettrack.repository.IncomeRepository;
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
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserService      userService;

    // ── Create ───────────────────────────────────────────────

    @Transactional
    public IncomeResponse create(IncomeRequest request, String email) {
        User user = userService.getByEmail(email);

        Income income = Income.builder()
                .amount(request.getAmount())
                .description(request.getDescription())
                .category(request.getCategory())
                .date(request.getDate())
                .user(user)
                .build();

        income = incomeRepository.save(income);
        log.info("Income created: id={} user={}", income.getId(), email);
        return IncomeResponse.from(income);
    }

    // ── Read ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public IncomeResponse getById(Long id, String email) {
        User   user   = userService.getByEmail(email);
        Income income = incomeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income", id));
        return IncomeResponse.from(income);
    }

    @Transactional(readOnly = true)
    public PageResponse<IncomeResponse> getAll(String email, int page, int size) {
        User     user     = userService.getByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<IncomeResponse> result = incomeRepository
                .findByUserIdOrderByDateDesc(user.getId(), pageable)
                .map(IncomeResponse::from);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PageResponse<IncomeResponse> getByDateRange(
            String email, LocalDate from, LocalDate to, int page, int size) {

        User     user     = userService.getByEmail(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        Page<IncomeResponse> result = incomeRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(user.getId(), from, to, pageable)
                .map(IncomeResponse::from);
        return PageResponse.from(result);
    }

    // ── Update ───────────────────────────────────────────────

    @Transactional
    public IncomeResponse update(Long id, IncomeRequest request, String email) {
        User   user   = userService.getByEmail(email);
        Income income = incomeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income", id));

        income.setAmount(request.getAmount());
        income.setDescription(request.getDescription());
        income.setCategory(request.getCategory());
        income.setDate(request.getDate());

        income = incomeRepository.save(income);
        log.info("Income updated: id={} user={}", id, email);
        return IncomeResponse.from(income);
    }

    // ── Delete ───────────────────────────────────────────────

    @Transactional
    public void delete(Long id, String email) {
        User   user   = userService.getByEmail(email);
        Income income = incomeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Income", id));
        incomeRepository.delete(income);
        log.info("Income deleted: id={} user={}", id, email);
    }
}
