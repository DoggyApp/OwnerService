package com.example.OwnerService.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_invitations")
public class EventInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invitation_id")
    private int id;

    @NotNull(message = "Event is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "event_id")
    @JsonIgnoreProperties({"userAttendees", "ownerAttendees", "dogs", "creator", "ownerCreator", "room"})
    private Event event;

    @NotNull(message = "Sender is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id")
    @JsonIgnoreProperties({"friends", "favoriteOrganizations", "dogs", "password",
                            "email", "phoneNumber", "address", "birthday", "latitude", "longitude"})
    private Owner sender;

    @NotNull(message = "Recipient is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "recipient_id")
    @JsonIgnoreProperties({"friends", "favoriteOrganizations", "dogs", "password",
                            "email", "phoneNumber", "address", "birthday", "latitude", "longitude"})
    private Owner recipient;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public int getId()                  { return id; }
    public Event getEvent()             { return event; }
    public Owner getSender()            { return sender; }
    public Owner getRecipient()         { return recipient; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setEvent(Event event)         { this.event = event; }
    public void setSender(Owner sender)       { this.sender = sender; }
    public void setRecipient(Owner recipient) { this.recipient = recipient; }
}
