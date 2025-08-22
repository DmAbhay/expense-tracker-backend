package com.krishna.service;

import com.krishna.entity.Expense;
import com.krishna.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public Expense saveExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id).orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    public List<Expense> getExpenseByEmail(String email) {
        List<Expense> expenses = expenseRepository.findAllByEmail(email);
        if (expenses.isEmpty()) {
            throw new RuntimeException("Expense not found for email: " + email);
        }
        return expenses;
    }


    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }
}