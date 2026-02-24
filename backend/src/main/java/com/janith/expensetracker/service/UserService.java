package com.janith.expensetracker.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.janith.expensetracker.entity.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Service
public class UserService {

    private static final String COLLECTION_NAME = "users";
    private final Firestore firestore;

    public UserService(Firestore firestore) {
        this.firestore = firestore;
    }

    public User save(User user) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            
            Map<String, Object> userData = new HashMap<>();
            userData.put("email", user.getEmail());
            userData.put("password", user.getPassword());
            userData.put("name", user.getName());

            if (user.getId() == null || user.getId().isEmpty()) {
                // Create new document with auto-generated ID
                DocumentReference docRef = collection.document();
                user.setId(docRef.getId());
                userData.put("id", user.getId());
                docRef.set(userData).get();
            } else {
                // Update existing document
                userData.put("id", user.getId());
                collection.document(user.getId()).set(userData).get();
            }

            return user;
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to save user: " + e.getMessage(), e);
        }
    }

    public Optional<User> findByEmail(String email) {
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            Query query = collection.whereEqualTo("email", email);
            ApiFuture<QuerySnapshot> querySnapshot = query.get();

            for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
                User user = documentToUser(document);
                return Optional.of(user);
            }

            return Optional.empty();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find user by email: " + e.getMessage(), e);
        }
    }

    public Optional<User> findById(String id) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                return Optional.of(documentToUser(document));
            }

            return Optional.empty();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Failed to find user by id: " + e.getMessage(), e);
        }
    }

    private User documentToUser(DocumentSnapshot document) {
        User user = new User();
        user.setId(document.getId());
        user.setEmail(document.getString("email"));
        user.setPassword(document.getString("password"));
        user.setName(document.getString("name"));
        return user;
    }
}
