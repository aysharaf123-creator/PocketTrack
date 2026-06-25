package com.pockettrack.repository;

import com.pockettrack.model.Income;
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
public interface IncomeRepository extends JpaRepository<Income, Long> {

    // ── Basic finders ────────────────────────────────────────

    /** All incomes that belong to the given user, newest first. */
    Page<Income> findByUserIdOrderByDateDesc(Long userId, Pageable pageable);

    /** All incomes for a user (no pagination) — useful for CSV export. */
    List<Income> findByUserIdOrderByDateDesc(Long userId);

    /**
     * Ownership check: find by id only if it belongs to this user.
     * Prevents one user from reading/modifying another user's records.
     */
    Optional<Income> findByIdAndUserId(Long id, Long userId);

    // ── Date-range finders ───────────────────────────────────

    /** Incomes within a date range for a user, newest first. */
    Page<Income> findByUserIdAndDateBetweenOrderByDateDesc(
            Long userId, LocalDate from, LocalDate to, Pageable pageable);

    // ── Category finders ─────────────────────────────────────

    /** Incomes for a user filtered by category, newest first. */
    Page<Income> findByUserIdAndCategoryOrderByDateDesc(
            Long userId, String category, Pageable pageable);

    // ── Aggregations (used by DashboardService) ──────────────

    /** Sum of all incomes for a user — returns null if no rows exist. */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user.id = :userId")
    BigDecimal sumAmountByUserId(@Param("userId") Long userId);

    /** Sum of incomes within a date range. */
    @Query("""
            SELECT COALESCE(SUM(i.amount), 0)
            FROM Income i
            WHERE i.user.id = :userId
              AND i.date BETWEEN :from AND :to
            """)
    BigDecimal sumAmountByUserIdAndDateBetween(
            @Param("userId") Long userId,
            @Param("from")   LocalDate from,
            @Param("to")     LocalDate to);

    /** Per-category totals — returned as [category, total] pairs. */
    @Query("""
            SELECT i.category, COALESCE(SUM(i.amount), 0)
            FROM Income i
            WHERE i.user.id = :userId
            GROUP BY i.category
            ORDER BY SUM(i.amount) DESC
            """)
    List<Object[]> sumByCategory(@Param("userId") Long userId);
}
