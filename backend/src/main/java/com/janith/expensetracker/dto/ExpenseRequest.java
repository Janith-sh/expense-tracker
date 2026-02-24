package com.janith.expensetracker.dto;

import java.math.BigDecimal;

public class ExpenseRequest {
    
    private String title;
    private BigDecimal amount;
    private String category;
    private String date; // Format: yyyy-MM-dd

    public ExpenseRequest() {}

    public ExpenseRequest(String title, BigDecimal amount, String category, String date) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
