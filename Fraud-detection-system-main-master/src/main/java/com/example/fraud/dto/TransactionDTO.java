package com.example.fraud.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {
    private Long id;
    private BigDecimal amount;
    private String location;
    private LocalDateTime timestamp;
    private String status;
    private String username;

    public TransactionDTO() {}

    public TransactionDTO(Long id, BigDecimal amount, String location, LocalDateTime timestamp, String status, String username) {
        this.id = id;
        this.amount = amount;
        this.location = location;
        this.timestamp = timestamp;
        this.status = status;
        this.username = username;
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
