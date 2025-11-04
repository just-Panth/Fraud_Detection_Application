package com.example.fraud.service;

import com.example.fraud.dto.DashboardSummaryDTO;
import com.example.fraud.dto.TransactionDTO;
import com.example.fraud.dto.TransactionRequestDTO;
import com.example.fraud.model.Transaction;
import com.example.fraud.model.TransactionStatus;
import com.example.fraud.model.User;
import com.example.fraud.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {


    @Autowired
    private TransactionRepository transactionRepository;

    // Fetch dashboard stats for admin
    public DashboardSummaryDTO getSummaryStats() {
        long approvedCount = transactionRepository.countByStatus(TransactionStatus.APPROVED);
        long flaggedCount = transactionRepository.countByStatus(TransactionStatus.FLAGGED);
        long pendingCount = transactionRepository.countByStatus(TransactionStatus.PENDING);
        return new DashboardSummaryDTO(approvedCount, flaggedCount, pendingCount);
    }

    // Fetch all transactions for admin panel
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Fetch transactions for a specific user
    public List<Transaction> findTransactionsByUser(User user) {
        return transactionRepository.findByUserOrderByTimestampDesc(user);
    }

    // Fetch transactions for a specific user as DTOs (for frontend)
    public List<TransactionDTO> findTransactionsByUserDto(User user) {
        return findTransactionsByUser(user)
                .stream()
                .map(TransactionDTO::new) // convert each Transaction to TransactionDTO
                .collect(Collectors.toList());
    }

    // 🧠 Create a new transaction with fraud detection logic
    public Transaction createTransaction(TransactionRequestDTO request, User user) {

        // Fetch user's recent transactions (within the last 2 minutes)
        LocalDateTime twoMinutesAgo = LocalDateTime.now().minusMinutes(2);
        List<Transaction> recentTransactions = transactionRepository.findByUserOrderByTimestampDesc(user);

        long recentCount = recentTransactions.stream()
                .filter(tx -> tx.getTimestamp().isAfter(twoMinutesAgo))
                .count();

        // Check fraud rule: 4 or more in 2 mins
        boolean suspiciousActivity = recentCount >= 4;

        // Create new transaction
        Transaction transaction = new Transaction(
                BigDecimal.valueOf(request.getAmount()),
                request.getLocation(),
                user
        );

        // If too many transactions, flag it
        if (suspiciousActivity) {
            transaction.setStatus(TransactionStatus.FLAGGED);
        } else {
            transaction.setStatus(TransactionStatus.PENDING);
        }

        transaction.setTimestamp(LocalDateTime.now());

        transactionRepository.save(transaction);

        // Return the transaction (frontend will check if flagged)
        return transaction;
    }


}


