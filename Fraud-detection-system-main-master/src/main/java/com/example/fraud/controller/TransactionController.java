package com.example.fraud.controller;

import com.example.fraud.dto.TransactionDTO;
import com.example.fraud.dto.TransactionRequestDTO;
import com.example.fraud.model.User;
import com.example.fraud.repository.UserRepository;
import com.example.fraud.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {


    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    // Fetch logged-in user's transaction history
    @GetMapping("/my-history")
    public ResponseEntity<List<TransactionDTO>> getMyHistory(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        return userRepository.findByEmail(authentication.getName())
                .map(user -> ResponseEntity.ok(transactionService.findTransactionsByUserDto(user)))
                .orElse(ResponseEntity.status(401).build());
    }

    // Create a new transaction request
    @PostMapping("/request")
    public ResponseEntity<?> requestTransaction(@RequestBody TransactionRequestDTO request, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .map(user -> {
                    try {
                        var saved = transactionService.createTransaction(request, user);
                        // Return the DTO of the newly created transaction
                        var transactionDto = transactionService.findTransactionsByUserDto(user)
                                .stream()
                                .filter(dto -> dto.getId().equals(saved.getId()))
                                .findFirst()
                                .orElse(null);
                        return ResponseEntity.ok(transactionDto);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        return ResponseEntity.status(500).body("Failed to create transaction: " + ex.getMessage());
                    }
                })
                .orElse(ResponseEntity.status(401).body("User not found"));
    }


}

