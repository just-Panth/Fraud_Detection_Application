package com.example.fraud.repository;

import com.example.fraud.model.Transaction;
import com.example.fraud.model.TransactionStatus;
import com.example.fraud.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Count transactions by status (for dashboard summary)
    long countByStatus(TransactionStatus status);

    // Fetch all transactions for a specific user, ordered by time (latest first)
    List<Transaction> findByUserOrderByTimestampDesc(User user);
}
