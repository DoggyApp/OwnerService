package com.example.OwnerService.controller;

import com.example.OwnerService.dto.DogPublicDto;
import com.example.OwnerService.models.*;
import com.example.OwnerService.service.OwnerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/owner")
public class OwnerController {

    private static final String SESSION_KEY = "ownerId";

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    // ── Profile ──────────────────────────────────────────────────────────────

    // PUT /owner/profile
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Owner updates, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.update(ownerId, updates));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // PUT /owner/password
    // Body: { "oldPassword": "...", "newPassword": "..." }
    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || newPassword == null)
            return ResponseEntity.badRequest().body("oldPassword and newPassword are required");
        try {
            ownerService.changePassword(ownerId, oldPassword, newPassword);
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── Search ───────────────────────────────────────────────────────────────

    // GET /owner/search?handle=
    // Returns minimal public info (id, name, handle) — enough to send a friend request.
    // Requires owner session; private fields are never exposed to non-friends.
    @GetMapping("/search")
    public ResponseEntity<?> searchByHandle(@RequestParam String handle, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.findByHandleForSearch(handle));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Dogs ─────────────────────────────────────────────────────────────────

    // GET /owner/dogs
    @GetMapping("/dogs")
    public ResponseEntity<?> getDogs(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        List<DogPublicDto> dogs = ownerService.getDogsByOwner(ownerId)
            .stream()
            .map(DogPublicDto::forEvent)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dogs);
    }

    // ── Events ───────────────────────────────────────────────────────────────

    // GET /owner/my-events
    // Returns only events the logged-in owner is attending or created.
    @GetMapping("/my-events")
    public ResponseEntity<?> getMyEvents(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getOwnEvents(ownerId));
    }

    // GET /owner/event/dog/{dogId}
    @GetMapping("/event/dog/{dogId}")
    public ResponseEntity<?> getEventsByDog(@PathVariable int dogId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getEventsByDog(ownerId, dogId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // POST /owner/event/add
    @PostMapping("/event/add")
    public ResponseEntity<?> createEvent(@Valid @RequestBody Event event, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ownerService.createEvent(event, ownerId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT /owner/event/{id}/edit
    @PutMapping("/event/{id}/edit")
    public ResponseEntity<?> editEvent(@PathVariable int id,
                                       @RequestBody Event updates,
                                       HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.editEvent(id, ownerId, updates));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/event/{id}
    @DeleteMapping("/event/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable int id, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteEvent(id, ownerId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/event/{eventId}/attend
    @DeleteMapping("/event/{eventId}/attend")
    public ResponseEntity<?> leaveEvent(@PathVariable int eventId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.leaveEvent(ownerId, eventId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST /owner/event/{eventId}/dog/{dogId}
    @PostMapping("/event/{eventId}/dog/{dogId}")
    public ResponseEntity<?> addDogToEvent(@PathVariable int eventId,
                                           @PathVariable int dogId,
                                           HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.addDogToEvent(ownerId, eventId, dogId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/event/{eventId}/dog/{dogId}
    // Owners can only remove their own dogs from an event.
    @DeleteMapping("/event/{eventId}/dog/{dogId}")
    public ResponseEntity<?> removeDogFromEvent(@PathVariable int eventId,
                                                @PathVariable int dogId,
                                                HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.removeDogFromEvent(ownerId, eventId, dogId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // GET /owner/event/{eventId}/users
    // Returns the list of user (org employee) attendees for an event.
    @GetMapping("/event/{eventId}/users")
    public ResponseEntity<?> getUserAttendees(@PathVariable int eventId, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getUserAttendees(eventId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Friends ───────────────────────────────────────────────────────────────

    // GET /owner/friends
    // Returns friends with PII scrubbed. Dogs and favorite orgs are visible.
    @GetMapping("/friends")
    public ResponseEntity<?> getFriends(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getFriendsScrubbed(ownerId));
    }

    // GET /owner/friends/search?q={query}
    @GetMapping("/friends/search")
    public ResponseEntity<?> searchFriends(@RequestParam String q, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.searchFriends(ownerId, q));
    }

    // DELETE /owner/friend/{handle}
    @DeleteMapping("/friend/{handle}")
    public ResponseEntity<?> removeFriend(@PathVariable String handle, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.removeFriendByHandle(ownerId, handle);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Friend Requests ───────────────────────────────────────────────────────

    // POST /owner/friend-request/{handle}
    @PostMapping("/friend-request/{handle}")
    public ResponseEntity<?> sendFriendRequest(@PathVariable String handle, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ownerService.sendFriendRequestByHandle(ownerId, handle));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /owner/friend-requests/pending
    @GetMapping("/friend-requests/pending")
    public ResponseEntity<?> getPendingRequests(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getPendingRequests(ownerId));
    }

    // GET /owner/friend-requests/sent
    @GetMapping("/friend-requests/sent")
    public ResponseEntity<?> getSentRequests(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getSentRequests(ownerId));
    }

    // POST /owner/friend-request/{requestId}/accept
    @PostMapping("/friend-request/{requestId}/accept")
    public ResponseEntity<?> acceptRequest(@PathVariable int requestId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.acceptFriendRequest(requestId, ownerId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // POST /owner/friend-request/{requestId}/reject
    @PostMapping("/friend-request/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable int requestId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.rejectFriendRequest(requestId, ownerId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Favorite Organizations ─────────────────────────────────────────────────

    // GET /owner/favorites
    @GetMapping("/favorites")
    public ResponseEntity<?> getFavorites(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getFavoriteOrgsScrubbed(ownerId));
    }

    // POST /owner/favorite/{orgId}
    @PostMapping("/favorite/{orgId}")
    public ResponseEntity<?> addFavorite(@PathVariable int orgId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.addFavoriteOrganization(ownerId, orgId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /owner/favorite/{orgId}
    @DeleteMapping("/favorite/{orgId}")
    public ResponseEntity<?> removeFavorite(@PathVariable int orgId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        ownerService.removeFavoriteOrganization(ownerId, orgId);
        return ResponseEntity.noContent().build();
    }

    // ── Organizations (owner-facing) ──────────────────────────────────────────

    // GET /owner/org/{orgId}
    @GetMapping("/org/{orgId}")
    public ResponseEntity<?> getOrg(@PathVariable int orgId, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getOrgPublicView(orgId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /owner/search-orgs/name?name=
    @GetMapping("/search-orgs/name")
    public ResponseEntity<?> searchOrgsByName(@RequestParam String name, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        return ResponseEntity.ok(ownerService.searchOrgsByName(name));
    }

    // GET /owner/search-orgs/service?service=
    @GetMapping("/search-orgs/service")
    public ResponseEntity<?> searchOrgsByService(@RequestParam String service, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        return ResponseEntity.ok(ownerService.searchOrgsByService(service));
    }

    // GET /owner/org/{orgId}/services
    @GetMapping("/org/{orgId}/services")
    public ResponseEntity<?> getOrgServices(@PathVariable int orgId, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getOrgServices(orgId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /owner/org/{orgId}/mean-rating
    @GetMapping("/org/{orgId}/mean-rating")
    public ResponseEntity<?> getOrgMeanRating(@PathVariable int orgId, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getOrgMeanRating(orgId));
    }

    // ── Reviews ───────────────────────────────────────────────────────────────

    // GET /owner/org/{orgId}/reviews
    @GetMapping("/org/{orgId}/reviews")
    public ResponseEntity<?> getReviews(@PathVariable int orgId, HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        try {
            return ResponseEntity.ok(ownerService.getReviewsByOrg(orgId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // POST /owner/org/{orgId}/review
    // Body: { "rating": 1-5, "comment": "..." }
    @PostMapping("/org/{orgId}/review")
    public ResponseEntity<?> submitReview(@PathVariable int orgId,
                                          @Valid @RequestBody Review review,
                                          HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.submitReview(ownerId, orgId, review));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /owner/review/{reviewId}
    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable int reviewId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.deleteReview(ownerId, reviewId);
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Event Invitations ─────────────────────────────────────────────────────

    // POST /owner/event/{eventId}/invite/{friendId}
    @PostMapping("/event/{eventId}/invite/{friendId}")
    public ResponseEntity<?> sendInvitation(@PathVariable int eventId,
                                            @PathVariable int friendId,
                                            HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.sendInvitation(ownerId, eventId, friendId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /owner/invitations
    @GetMapping("/invitations")
    public ResponseEntity<?> getInvitations(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getInvitations(ownerId));
    }

    // POST /owner/invitation/{id}/accept
    @PostMapping("/invitation/{id}/accept")
    public ResponseEntity<?> acceptInvitation(@PathVariable int id, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.acceptInvitation(id, ownerId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/invitation/{id}  (decline)
    @DeleteMapping("/invitation/{id}")
    public ResponseEntity<?> declineInvitation(@PathVariable int id, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.declineInvitation(id, ownerId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // GET /owner/event/{eventId}/invitations  (host sees all pending invitations they sent)
    @GetMapping("/event/{eventId}/invitations")
    public ResponseEntity<?> getEventInvitations(@PathVariable int eventId, HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getEventInvitations(ownerId, eventId));
    }

    // DELETE /owner/event/{eventId}/invitation/{invitationId}  (host cancels a sent invitation)
    @DeleteMapping("/event/{eventId}/invitation/{invitationId}")
    public ResponseEntity<?> cancelEventInvitation(@PathVariable int eventId,
                                                   @PathVariable int invitationId,
                                                   HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.cancelEventInvitation(ownerId, invitationId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // DELETE /owner/event/{eventId}/attendee/{attendeeId}  (host removes an owner attendee)
    @DeleteMapping("/event/{eventId}/attendee/{attendeeId}")
    public ResponseEntity<?> removeOwnerAttendee(@PathVariable int eventId,
                                                 @PathVariable int attendeeId,
                                                 HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            ownerService.removeOwnerAttendeeFromEvent(ownerId, eventId, attendeeId);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    // ── Registration Requests ─────────────────────────────────────────────────

    // POST /owner/registration-request?dogId=&orgId=
    // Ownership of dogId is verified against the session owner inside the service
    // via verifyDogOwnership — a doctored dogId returns 403, not 404.
    @PostMapping("/registration-request")
    public ResponseEntity<?> sendRegistrationRequest(@RequestParam int dogId,
                                                     @RequestParam int orgId,
                                                     HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.sendRegistrationRequest(ownerId, dogId, orgId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            // dogId belongs to a different owner
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalStateException e) {
            // duplicate request for the same dog + org
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /owner/registration-requests/sent
    @GetMapping("/registration-requests/sent")
    public ResponseEntity<?> getSentRegistrationRequests(HttpSession session) {
        Integer ownerId = sessionId(session);
        if (ownerId == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getSentRegistrationRequests(ownerId));
    }

    // ── Nearby ───────────────────────────────────────────────────────────────

    // GET /owner/nearby-orgs?lat=&lng=&miles=
    @GetMapping("/nearby-orgs")
    public ResponseEntity<?> getNearbyOrgs(@RequestParam double lat,
                                           @RequestParam double lng,
                                           @RequestParam double miles,
                                           HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getNearbyOrganizations(lat, lng, miles));
    }

    // GET /owner/nearby-events?lat=&lng=&miles=
    @GetMapping("/nearby-events")
    public ResponseEntity<?> getNearbyEvents(@RequestParam double lat,
                                             @RequestParam double lng,
                                             @RequestParam double miles,
                                             HttpSession session) {
        if (sessionId(session) == null) return unauthorized();
        return ResponseEntity.ok(ownerService.getNearbyEvents(lat, lng, miles));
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
