package com.krishna.controller;

import com.krishna.entity.Group;
import com.krishna.service.GroupService;
import com.krishna.util.UniqueIdService;
import com.krishna.entity.Expense;
import com.krishna.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/expense-tracker")
@RequiredArgsConstructor
public class ExpenseTrackerController {

    private final ExpenseService expenseService;
    private final UniqueIdService uniqueIdService;
    private final GroupService groupService;

    @PostMapping
    public Expense addExpense(@RequestBody Expense expense) {
        return expenseService.saveExpense(expense);
    }

    @GetMapping
    public List<Expense> getAllExpenses() {
        return expenseService.getAllExpenses();
    }

    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable Long id) {
        return expenseService.getExpenseById(id);
    }


    @DeleteMapping("/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return "Expense deleted successfully";
    }

    @PutMapping
    public Expense updateExpense(@RequestBody Expense expense) {
        return expenseService.saveExpense(expense);
    }


    @GetMapping("/find-all-by-email")
    public ResponseEntity<?> getExpenseByEmail(@RequestParam String email) {
        return ResponseEntity.ok(expenseService.getExpenseByEmail(email));
    }


    @PostMapping("/add-group")
    public ResponseEntity<?> addGroup(@RequestBody Group group){
        System.out.println(group);
        return ResponseEntity.ok(groupService.addGroup(group));
    }


    @GetMapping("/test")
    public ResponseEntity<?> test(){
        return ResponseEntity.ok("You have accessed secure api");

    }

    @GetMapping("/get-all-group-by-email")
    public ResponseEntity<?> getAllGroupByEmail(@RequestParam String email){
        return ResponseEntity.ok(groupService.getAllGroupsByEmail(email));
    }

    @PostMapping("/join-existing-group")
    public ResponseEntity<?> joinExistingGroup(@RequestBody Group group){
        return ResponseEntity.ok(groupService.joinExistingGroup(group));
    }

}
