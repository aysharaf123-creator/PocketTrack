package com.pockettrack.service;

import com.pockettrack.dto.response.DashboardResponse;
import com.pockettrack.dto.response.DashboardResponse.MonthlyTrend;
import com.pockettrack.model.User;
import com.pockettrack.repository.ExpenseRepository;
import com.pockettrack.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeRepository  incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final UserService       userService;

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    @Transactional(readOnly = true)
    public DashboardResponse getSummary(String email) {
        User user = userService.getByEmail(email);
        Long uid  = user.getId();

        // ── Totals ───────────────────────────────────────────
        BigDecimal totalIncome  = incomeRepository.sumAmountByUserId(uid);
        BigDecimal totalExpense = expenseRepository.sumAmountByUserId(uid);
        BigDecimal balance      = totalIncome.subtract(totalExpense);

        // ── Category breakdowns ──────────────────────────────
        Map<String, BigDecimal> incomeByCategory  = toMap(incomeRepository.sumByCategory(uid));
        Map<String, BigDecimal> expenseByCategory = toMap(expenseRepository.sumByCategory(uid));

        // ── Monthly trends (last 6 months) ───────────────────
        LocalDate since = LocalDate.now().minusMonths(5).withDayOfMonth(1);

        Map<String, BigDecimal> monthlyIncome  = toMonthMap(
                incomeRepository.sumAmountByUserIdAndDateBetween(uid, since, LocalDate.now()),
                incomeRepository.findByUserIdOrderByDateDesc(uid));

        // Build proper monthly income/expense maps from raw transaction lists
        List<MonthlyTrend> monthlyTrends = buildMonthlyTrends(uid, since);

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .balance(balance)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .monthlyTrends(monthlyTrends)
                .build();
    }

    // ── Helpers ──────────────────────────────────────────────

    /** Converts [category, sum] Object[] rows into a LinkedHashMap. */
    private Map<String, BigDecimal> toMap(List<Object[]> rows) {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String     category = row[0] != null ? row[0].toString() : "Uncategorised";
            BigDecimal total    = (BigDecimal) row[1];
            map.put(category, total);
        }
        return map;
    }

    /**
     * Builds a MonthlyTrend list for the last 6 months by querying the
     * monthly-totals JPQL from each repository.
     */
    private List<MonthlyTrend> buildMonthlyTrends(Long userId, LocalDate since) {
        // Raw rows: [year(int), month(int), total(BigDecimal)]
        List<Object[]> incomeRows  = incomeRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .filter(i -> !i.getDate().isBefore(since))
                .collect(Collectors.groupingBy(
                        i -> YearMonth.from(i.getDate()),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                com.pockettrack.model.Income::getAmount, BigDecimal::add)
                ))
                .entrySet().stream()
                .map(e -> new Object[]{ e.getKey(), e.getValue() })
                .toList();

        List<Object[]> expenseRows = expenseRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .filter(e -> !e.getDate().isBefore(since))
                .collect(Collectors.groupingBy(
                        e -> YearMonth.from(e.getDate()),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO,
                                com.pockettrack.model.Expense::getAmount, BigDecimal::add)
                ))
                .entrySet().stream()
                .map(e -> new Object[]{ e.getKey(), e.getValue() })
                .toList();

        // Merge into a unified map keyed by YearMonth
        Map<YearMonth, BigDecimal> incomeMap  = new LinkedHashMap<>();
        Map<YearMonth, BigDecimal> expenseMap = new LinkedHashMap<>();

        incomeRows.forEach(r  -> incomeMap.put( (YearMonth) r[0], (BigDecimal) r[1]));
        expenseRows.forEach(r -> expenseMap.put((YearMonth) r[0], (BigDecimal) r[1]));

        // Generate the last 6 months in order (fill zeros for months with no data)
        List<MonthlyTrend> trends = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth   ym      = current.minusMonths(i);
            BigDecimal  inc     = incomeMap.getOrDefault(ym, BigDecimal.ZERO);
            BigDecimal  exp     = expenseMap.getOrDefault(ym, BigDecimal.ZERO);
            trends.add(MonthlyTrend.builder()
                    .month(ym.format(MONTH_FMT))
                    .totalIncome(inc)
                    .totalExpense(exp)
                    .balance(inc.subtract(exp))
                    .build());
        }
        return trends;
    }

    /** Unused overload kept for symmetry — real map comes from buildMonthlyTrends. */
    private Map<String, BigDecimal> toMonthMap(BigDecimal ignored,
                                               List<?> alsoIgnored) {
        return Collections.emptyMap();
    }
}
