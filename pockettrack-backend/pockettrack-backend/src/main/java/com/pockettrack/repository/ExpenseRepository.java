package com.pockettrack.repository;

import com.pockettrack.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // ── Basic finders ────────────────────────────────────────

    /** All expenses that belong to the given user, newest first. */
    Page<Expense> findByUserIdOrderByDateDesc(Long userId, Pageable pageable);

    /** All expenses for a user (no pagination) — useful for CSV export. */
    List<Expense> findByUserIdOrderByDateDesc(Long userId);

    /**
     * Ownership check: find by id only if it belongs to this user.
     * Prevents one user from reading/modifying another user's records.
     */
    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    // ── Date-range finders ───────────────────────────────────

    /** Expenses within a date range for a user, newest first. */
    Page<Expense> findByUserIdAndDateBetweenOrderByDateDesc(
            Long userId, LocalDate from, LocalDate to, Pageable pageable);

    // ── Category finders ─────────────────────────────────────

    /** Expenses for a user filtered by category, newest first. */
    Page<Expense> findByUserIdAndCategoryOrderByDateDesc(
            Long userId, String category, Pageable pageable);

    // ── Aggregations (used by DashboardService) ──────────────

    /** Sum of all expenses for a user — returns 0 if no rows exist. */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal sumAmountByUserId(@Param("userId") Long userId);

    /** Sum of expenses within a date range. */
    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.user.id = :userId
              AND e.date BETWEEN :from AND :to
            """)
    BigDecimal sumAmountByUserIdAndDateBetween(
            @Param("userId") Long userId,
            @Param("from")   LocalDate from,
            @Param("to")     LocalDate to);

    /** Per-category totals — returned as [category, total] pairs. */
    @Query("""
            SELECT e.category, COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.user.id = :userId
            GROUP BY e.category
            ORDER BY SUM(e.amount) DESC
            """)
    List<Object[]> sumByCategory(@Param("userId") Long userId);

    /** Monthly expense totals for trend charts — returns [year, month, total]. */
    @Query("""
            SELECT YEAR(e.date), MONTH(e.date), COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.user.id = :userId
              AND e.date >= :since
            GROUP BY YEAR(e.date), MONTH(e.date)
            ORDER BY YEAR(e.date), MONTH(e.date)
            """)
    List<Object[]> monthlyTotals(
            @Param("userId") Long userId,
            @Param("since")  LocalDate since);
}
