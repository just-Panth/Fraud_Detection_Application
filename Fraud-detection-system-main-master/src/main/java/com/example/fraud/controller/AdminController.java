package com.example.fraud.controller;

import com.example.fraud.model.Transaction;
import com.example.fraud.model.TransactionStatus;
import com.example.fraud.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/admin/transactions")
public class AdminController {

    @Autowired
    private TransactionRepository transactionRepository;

    // ✅ GET all transactions
    @GetMapping
    public ResponseEntity<?> getAllTransactions() {
        return ResponseEntity.ok(transactionRepository.findAll());
    }

    // ✅ PUT: Approve transaction
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveTransaction(@PathVariable Long id) {
        Optional<Transaction> opt = transactionRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Transaction tx = opt.get();
        tx.setStatus(TransactionStatus.APPROVED);
        transactionRepository.save(tx);

        return ResponseEntity.ok("Transaction approved successfully");
    }

    // ✅ PUT: Flag transaction (this is the missing part!)
    @PutMapping("/{id}/flag")
    public ResponseEntity<?> flagTransaction(@PathVariable Long id) {
        Optional<Transaction> opt = transactionRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Transaction tx = opt.get();
        tx.setStatus(TransactionStatus.FLAGGED);
        transactionRepository.save(tx);

        return ResponseEntity.ok("Transaction flagged successfully");
    }
}


