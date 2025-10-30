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

    @GetMapping("/my-history")
    public ResponseEntity<List<TransactionDTO>> getMyHistory(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(transactionService.findTransactionsByUserDto(user));
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestTransaction(@RequestBody TransactionRequestDTO request, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return ResponseEntity.status(401).body("User not found");
        try {
            var saved = transactionService.createTransaction(request, user);
            // return the DTO of created transaction
            return ResponseEntity.ok(transactionService.findTransactionsByUserDto(user)
                    .stream().filter(d -> d.getId().equals(saved.getId())).findFirst().orElse(null));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body("Failed to create transaction: " + ex.getMessage());
        }
    }
}
