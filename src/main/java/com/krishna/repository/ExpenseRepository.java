package com.krishna.repository;

import com.krishna.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Optional<Expense> findByEmail(String email);
    List<Expense> findAllByEmail(String email);
}

