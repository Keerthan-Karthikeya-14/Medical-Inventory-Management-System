package com.inventory.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.model.User;
import com.inventory.repository.UserRepository;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin("*")
public class AdminUserController {

    private static final Logger logger = LoggerFactory.getLogger(AdminUserController.class);

    private final UserRepository repo;

    public AdminUserController(UserRepository repo) {
        this.repo = repo;
    }

    // GET all users
    @GetMapping
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    // ADD user (admin / emp)
    @PostMapping
    public ResponseEntity<Map<String, Object>> addUser(@RequestBody User user) {

        logger.info("Incoming addUser request: {}", user);

        user.setPassword("123456"); // default password
        user.setActive(true);

        try {
            User saved = repo.save(user);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("insertedId", saved.getId());
            resp.put("affectedRows", saved.getId() != null ? 1 : 0);

            logger.info("User saved: id={}, email={}, affectedRows={}", saved.getId(), saved.getEmail(), resp.get("affectedRows"));

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            logger.error("Error saving user: {}", e.getMessage(), e);
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
        }
    }

    // BLOCK / UNBLOCK user
    @PutMapping("/toggle/{id}")
    public ResponseEntity<Map<String, Object>> toggleUser(@PathVariable Long id) {

        try {
            User user = repo.findById(id).orElseThrow();
            boolean newState = !user.isActive();
            user.setActive(newState);
            User saved = repo.save(user);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("id", saved.getId());
            resp.put("active", saved.isActive());

            logger.info("Toggled user id={} active={}", saved.getId(), saved.isActive());

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            logger.error("Error toggling user id={}: {}", id, e.getMessage(), e);
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
        }
    }
}
