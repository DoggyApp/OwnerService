package com.example.OwnerService.controller;

import com.example.OwnerService.models.Owner;
import com.example.OwnerService.service.OwnerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.Collections;
import java.util.stream.Collectors;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/owner")
public class LoginController {

    private static final String SESSION_KEY = "ownerId";

    private final OwnerService ownerService;

    public LoginController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    // POST /owner/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Owner owner) {
        try {
            Owner saved = ownerService.register(owner);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id",        saved.getId(),
                "handle",    saved.getHandle(),
                "email",     saved.getEmail(),
                "firstName", saved.getFirstName(),
                "lastName",  saved.getLastName()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Registration failed");
        }
    }

    // GET /owner/handle-check?handle=
    @GetMapping("/handle-check")
    public ResponseEntity<?> handleCheck(@RequestParam String handle) {
        return ResponseEntity.ok(ownerService.isHandleTaken(handle));
    }

    // POST /owner/login
    // Body: { "email": "...", "password": "..." }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        String email    = body.get("email");
        String password = body.get("password");
        if (email == null || password == null) {
            return ResponseEntity.badRequest().body("email and password are required");
        }
        try {
            Owner owner = ownerService.authenticateByEmail(email, password);
            session.setAttribute(SESSION_KEY, owner.getId());

            // Establish a Spring Security authentication so anyRequest().authenticated() passes
            // for all protected endpoints after login.
            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList());
            SecurityContext sc = SecurityContextHolder.createEmptyContext();
            sc.setAuthentication(auth);
            SecurityContextHolder.setContext(sc);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

            return ResponseEntity.ok(owner);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    // GET /owner/session
    @GetMapping("/session")
    public ResponseEntity<?> session(HttpSession session) {
        Integer ownerId = (Integer) session.getAttribute(SESSION_KEY);
        if (ownerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        }
        try {
            return ResponseEntity.ok(ownerService.getById(ownerId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
    }

    // Returns one validation error message per failed field as a comma-separated string.
    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(errors);
    }

    // POST /owner/logout
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }
}
