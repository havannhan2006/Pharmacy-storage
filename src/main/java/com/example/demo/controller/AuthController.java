package com.example.demo.controller;

import com.example.demo.model.Account;
import com.example.demo.repository.AccountRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AccountRepository accountRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final Set<String> VALID_ROLES = Set.of(
            "SUPPLY_STAFF", "STORAGE_STAFF", "INSPECTOR", "GENERAL_STAFF"
    );

    public AuthController(AccountRepository accountRepo) {
        this.accountRepo = accountRepo;
    }

    public record RegisterRequest(
            String fullName,
            String companyId,
            String workingPosition,
            String email,
            String username,
            String password
    ) {}

    public record LoginRequest(String username, String password) {}

    // 1. POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.username() == null || req.username().isBlank()
                || req.password() == null || req.password().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required and password must be at least 6 characters."));
        }

        String role = (req.workingPosition() != null) ? req.workingPosition().trim().toUpperCase() : "GENERAL_STAFF";
        if (!VALID_ROLES.contains(role)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid workingPosition. Must be SUPPLY_STAFF, STORAGE_STAFF, INSPECTOR, or GENERAL_STAFF."));
        }

        if (accountRepo.existsByUsername(req.username().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username already exists."));
        }
        if (accountRepo.existsByEmail(req.email().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already exists."));
        }
        if (accountRepo.existsByCompanyId(req.companyId().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Company ID already exists."));
        }

        Account account = new Account();
        account.setFullName(req.fullName().trim());
        account.setCompanyId(req.companyId().trim());
        account.setWorkingPosition(role);
        account.setEmail(req.email().trim());
        account.setUsername(req.username().trim());
        account.setPasswordHash(passwordEncoder.encode(req.password()));

        Account saved = accountRepo.save(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(buildUserResponse(saved));
    }

    // 2. POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpSession session) {
        Optional<Account> opt = accountRepo.findByUsername(req.username() != null ? req.username().trim() : "");
        if (opt.isEmpty() || !passwordEncoder.matches(req.password(), opt.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password."));
        }

        Account acc = opt.get();
        session.setAttribute("USER_ID", acc.getId());
        session.setAttribute("USERNAME", acc.getUsername());
        session.setAttribute("ROLE", acc.getWorkingPosition());

        return ResponseEntity.ok(buildUserResponse(acc));
    }

    // 3. GET /api/auth/me  (Called by index.html on load to check login & show allowed tabs)
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Long userId = (Long) session.getAttribute("USER_ID");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not signed in."));
        }
        return accountRepo.findById(userId)
                .<ResponseEntity<?>>map(acc -> ResponseEntity.ok(buildUserResponse(acc)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Account not found.")));
    }

    // 4. POST /api/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    private Map<String, Object> buildUserResponse(Account acc) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", acc.getId());
        res.put("fullName", acc.getFullName());
        res.put("companyId", acc.getCompanyId());
        res.put("workingPosition", acc.getWorkingPosition());
        res.put("email", acc.getEmail());
        res.put("username", acc.getUsername());
        res.put("allowedTabs", getAllowedTabs(acc.getWorkingPosition()));
        return res;
    }

    private List<String> getAllowedTabs(String role) {
        return switch (role) {
            case "SUPPLY_STAFF" -> List.of("MAIN_SEARCH", "PURCHASING_PLAN", "PURCHASE_REQUEST");
            case "STORAGE_STAFF" -> List.of("MAIN_SEARCH", "PURCHASING_PLAN", "PURCHASE_REQUEST", "RECEIVING_INSPECTION");
            case "INSPECTOR" -> List.of("MAIN_SEARCH", "REQUEST_APPROVEMENT");
            default -> List.of("MAIN_SEARCH");
        };
    }
}