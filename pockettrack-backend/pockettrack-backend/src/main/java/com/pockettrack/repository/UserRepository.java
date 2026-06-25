package com.pockettrack.repository;

import com.pockettrack.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Look up a user by their email address (used during login). */
    Optional<User> findByEmail(String email);

    /** Quick existence check used during registration to prevent duplicates. */
    boolean existsByEmail(String email);

    /** Fetch a user together with their incomes in one query (avoids N+1). */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.incomes WHERE u.id = :id")
    Optional<User> findByIdWithIncomes(Long id);

    /** Fetch a user together with their expenses in one query (avoids N+1). */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.expenses WHERE u.id = :id")
    Optional<User> findByIdWithExpenses(Long id);
}
