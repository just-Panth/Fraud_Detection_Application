package com.example.fraud.service;

import com.example.fraud.dto.DashboardSummaryDTO;
import com.example.fraud.dto.TransactionRequestDTO;
import com.example.fraud.dto.TransactionDTO;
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

    public DashboardSummaryDTO getSummaryStats() {
        long approvedCount = transactionRepository.countByStatus(TransactionStatus.APPROVED);
        long flaggedCount = transactionRepository.countByStatus(TransactionStatus.FLAGGED);
        long pendingCount = transactionRepository.countByStatus(TransactionStatus.PENDING);
        return new DashboardSummaryDTO(approvedCount, flaggedCount, pendingCount);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // New: return DTOs for admin panel
    public List<TransactionDTO> getAllTransactionsDto() {
        return transactionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<Transaction> findTransactionsByUser(User user) {
        return transactionRepository.findByUserOrderByTimestampDesc(user);
    }

    // New: return user history as DTOs
    public List<TransactionDTO> findTransactionsByUserDto(User user) {
        return transactionRepository.findByUserOrderByTimestampDesc(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Transaction createTransaction(TransactionRequestDTO request, User user) {
        Transaction transaction = new Transaction();
        transaction.setAmount(BigDecimal.valueOf(request.getAmount()));
        transaction.setLocation(request.getLocation());
        transaction.setUser(user);
        transaction.setUsername(user.getUsername());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.PENDING);
        return transactionRepository.save(transaction);
    }

    // New helper: convert entity to DTO (avoid lazy-loading user fields by accessing username only)
    private TransactionDTO toDto(Transaction t) {
        String username = null;
        try {
            if (t.getUser() != null) username = t.getUser().getUsername();
        } catch (Exception ex) {
            // in case user relation is a proxy or not initialized, skip it (username stays null)
        }
        return new TransactionDTO(
                t.getId(),
                t.getAmount(),
                t.getLocation(),
                t.getTimestamp(),
                t.getStatus() == null ? null : t.getStatus().name(),
                username
        );
    }
}
