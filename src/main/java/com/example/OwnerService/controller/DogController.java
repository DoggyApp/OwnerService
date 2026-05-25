package com.example.OwnerService.controller;

import com.example.OwnerService.dto.DogPublicDto;
import com.example.OwnerService.models.*;
import com.example.OwnerService.service.OwnerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Handles all /owner/dog/... endpoints.
 *
 * Every method extracts the ownerId from the server-side HttpSession —
 * the client never supplies it, so it cannot be spoofed. The service layer
 * then re-validates ownership against the database before any write is
 * executed, so a doctored path variable (dogId, noteId, etc.) is rejected
 * with 403 before any data is touched.
 */
@RestController
@RequestMapping("/owner/dog")
public class DogController {

    private static final String SESSION_KEY = "ownerId";

    private final OwnerService ownerService;

    public DogController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    // ── Dog CRUD ──────────────────────────────────────────────────────────────

    // GET /owner/dog/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getDog(@PathVariable int id, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getDogForOwner(ownerId, id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDog(@PathVariable int id,
                                       @RequestBody Dog updates,
                                       HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.updateDog(ownerId, id, updates));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/dog/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDog(@PathVariable int id, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteDog(ownerId, id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // POST /owner/dog/add
    // Body: Dog fields plus an optional vaccines array, each with name and vaccinatedDate.
    // Expiration dates are computed server-side from the StandardVaccine enum.
    // Session identifies the owner — dog is always created under the logged-in owner only.
    @PostMapping("/add")
    public ResponseEntity<?> addDog(@Valid @RequestBody Dog dog, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            Dog saved = ownerService.addDog(ownerId, dog);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(DogPublicDto.forEvent(saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── Notes ─────────────────────────────────────────────────────────────────

    // POST /owner/dog/{dogId}/note
    @PostMapping("/{dogId}/note")
    public ResponseEntity<?> addNote(@PathVariable int dogId,
                                     @Valid @RequestBody Note body,
                                     HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.addNote(ownerId, dogId, body.getNote()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{dogId}/note/{noteId}
    @PutMapping("/{dogId}/note/{noteId}")
    public ResponseEntity<?> updateNote(@PathVariable int dogId,
                                        @PathVariable int noteId,
                                        @Valid @RequestBody Note body,
                                        HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.updateNote(ownerId, dogId, noteId, body.getNote()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/dog/{dogId}/note/{noteId}
    @DeleteMapping("/{dogId}/note/{noteId}")
    public ResponseEntity<?> deleteNote(@PathVariable int dogId,
                                        @PathVariable int noteId,
                                        HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteNote(ownerId, dogId, noteId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Alerts ────────────────────────────────────────────────────────────────

    // POST /owner/dog/{dogId}/alert
    @PostMapping("/{dogId}/alert")
    public ResponseEntity<?> addAlert(@PathVariable int dogId,
                                      @Valid @RequestBody Alert body,
                                      HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.addAlert(ownerId, dogId, body.getAlert()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{dogId}/alert/{alertId}
    @PutMapping("/{dogId}/alert/{alertId}")
    public ResponseEntity<?> updateAlert(@PathVariable int dogId,
                                         @PathVariable int alertId,
                                         @Valid @RequestBody Alert body,
                                         HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.updateAlert(ownerId, dogId, alertId, body.getAlert()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/dog/{dogId}/alert/{alertId}
    @DeleteMapping("/{dogId}/alert/{alertId}")
    public ResponseEntity<?> deleteAlert(@PathVariable int dogId,
                                         @PathVariable int alertId,
                                         HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteAlert(ownerId, dogId, alertId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Likes ─────────────────────────────────────────────────────────────────

    // POST /owner/dog/{dogId}/like
    @PostMapping("/{dogId}/like")
    public ResponseEntity<?> addLike(@PathVariable int dogId,
                                     @Valid @RequestBody Like body,
                                     HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.addLike(ownerId, dogId, body.getLike()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{dogId}/like/{likeId}
    @PutMapping("/{dogId}/like/{likeId}")
    public ResponseEntity<?> updateLike(@PathVariable int dogId,
                                        @PathVariable int likeId,
                                        @Valid @RequestBody Like body,
                                        HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.updateLike(ownerId, dogId, likeId, body.getLike()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/dog/{dogId}/like/{likeId}
    @DeleteMapping("/{dogId}/like/{likeId}")
    public ResponseEntity<?> deleteLike(@PathVariable int dogId,
                                        @PathVariable int likeId,
                                        HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteLike(ownerId, dogId, likeId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Vaccines ──────────────────────────────────────────────────────────────

    // GET /owner/dog/{dogId}/vaccines
    @GetMapping("/{dogId}/vaccines")
    public ResponseEntity<?> getVaccines(@PathVariable int dogId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getVaccines(ownerId, dogId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{dogId}/vaccine/{vaccineId}/renew
    // Sets vaccinatedDate to today and expirationDate to today + 1 year.
    @PutMapping("/{dogId}/vaccine/{vaccineId}/renew")
    public ResponseEntity<?> renewVaccine(@PathVariable int dogId,
                                          @PathVariable int vaccineId,
                                          HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.renewVaccine(ownerId, dogId, vaccineId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // PUT /owner/dog/{dogId}/vaccine/{vaccineId}/date
    // Body: { "vaccinatedDate": "YYYY-MM-DD" }
    @PutMapping("/{dogId}/vaccine/{vaccineId}/date")
    public ResponseEntity<?> setVaccinationDate(@PathVariable int dogId,
                                                @PathVariable int vaccineId,
                                                @RequestBody Map<String, String> body,
                                                HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        String dateStr = body.get("vaccinatedDate");
        if (dateStr == null || dateStr.isBlank())
            return ResponseEntity.badRequest().body("vaccinatedDate is required");
        try {
            LocalDate date = LocalDate.parse(dateStr);
            return ResponseEntity.ok(ownerService.setVaccinationDate(ownerId, dogId, vaccineId, date));
        } catch (java.time.format.DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Invalid date format — use YYYY-MM-DD");
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // POST /owner/dog/{dogId}/vaccine
    // Body: { "name": "...", "vaccinatedDate": "YYYY-MM-DD", "expirationDate": "YYYY-MM-DD" }
    @PostMapping("/{dogId}/vaccine")
    public ResponseEntity<?> addCustomVaccine(@PathVariable int dogId,
                                              @RequestBody Vaccine vaccine,
                                              HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.addCustomVaccine(ownerId, dogId, vaccine));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/dog/{dogId}/vaccine/{vaccineId}
    @DeleteMapping("/{dogId}/vaccine/{vaccineId}")
    public ResponseEntity<?> deleteVaccine(@PathVariable int dogId,
                                           @PathVariable int vaccineId,
                                           HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteVaccine(ownerId, dogId, vaccineId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Validation ───────────────────────────────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(errors);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Integer sessionId(HttpSession session) {
        return (Integer) session.getAttribute(SESSION_KEY);
    }

    private ResponseEntity<Void> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
