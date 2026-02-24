package com.janith.expensetracker.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.janith.expensetracker.entity.Expense;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class ExpenseService {

    private static final String COLLECTION_NAME = "expenses";
    private final Firestore firestore;

    public ExpenseService(Firestore firestore) {
        this.firestore = firestore;
    }

    public Expense save(Expense expense) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);

            Map<String, Object> expenseData = new HashMap<>();
            expenseData.put("title", expense.getTitle());
            expenseData.put("amount", expense.getAmount().doubleValue());
            expenseData.put("category", expense.getCategory());
            expenseData.put("date", expense.getDate().toString());
            expenseData.put("userId", expense.getUserId());

            if (expense.getId() == null || expense.getId().isEmpty()) {
                // Create new document with auto-generated ID
                DocumentReference docRef = collection.document();
                expense.setId(docRef.getId());
                expenseData.put("id", expense.getId());
                docRef.set(expenseData).get();
            } else {
                // Update existing document
                expenseData.put("id", expense.getId());
                collection.document(expense.getId()).set(expenseData).get();
            }

            return expense;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to save expense: " + e.getMessage(), e);
        }
    }

    public Optional<Expense> findById(String id) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                return Optional.of(documentToExpense(document));
            }

            return Optional.empty();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find expense by id: " + e.getMessage(), e);
        }
    }

    public List<Expense> findByUserIdOrderByDateDesc(String userId) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            Query query = collection.whereEqualTo("userId", userId);
            ApiFuture<QuerySnapshot> querySnapshot = query.get();

            List<Expense> expenses = new ArrayList<>();
            for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
                expenses.add(documentToExpense(document));
            }

            // Sort in memory by date descending
            expenses.sort((e1, e2) -> {
                if (e1.getDate() == null && e2.getDate() == null) return 0;
                if (e1.getDate() == null) return 1;
                if (e2.getDate() == null) return -1;
                return e2.getDate().compareTo(e1.getDate());
            });

            return expenses;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find expenses by user id: " + e.getMessage(), e);
        }
    }

    public List<Expense> findByUserIdAndCategory(String userId, String category) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            Query query = collection.whereEqualTo("userId", userId)
                    .whereEqualTo("category", category);
            ApiFuture<QuerySnapshot> querySnapshot = query.get();

            List<Expense> expenses = new ArrayList<>();
            for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
                expenses.add(documentToExpense(document));
            }

            return expenses;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find expenses by category: " + e.getMessage(), e);
        }
    }

    public List<Expense> findByUserIdAndDateBetween(String userId, LocalDate startDate, LocalDate endDate) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            Query query = collection.whereEqualTo("userId", userId)
                    .whereGreaterThanOrEqualTo("date", startDate.toString())
                    .whereLessThanOrEqualTo("date", endDate.toString());
            ApiFuture<QuerySnapshot> querySnapshot = query.get();

            List<Expense> expenses = new ArrayList<>();
            for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
                expenses.add(documentToExpense(document));
            }

            return expenses;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find expenses by date range: " + e.getMessage(), e);
        }
    }

    public void deleteById(String id) {
        try {
            firestore.collection(COLLECTION_NAME).document(id).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to delete expense: " + e.getMessage(), e);
        }
    }

    private Expense documentToExpense(DocumentSnapshot document) {
        Expense expense = new Expense();
        expense.setId(document.getId());
        expense.setTitle(document.getString("title"));
        
        Double amount = document.getDouble("amount");
        expense.setAmount(amount != null ? BigDecimal.valueOf(amount) : BigDecimal.ZERO);
        
        expense.setCategory(document.getString("category"));
        
        String dateStr = document.getString("date");
        expense.setDate(dateStr != null ? LocalDate.parse(dateStr) : null);
        
        expense.setUserId(document.getString("userId"));
        
        return expense;
    }
}
