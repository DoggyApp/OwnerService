package com.example.OwnerService.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "owner_friend_requests")
public class FriendRequest {

    public enum Status { PENDING, ACCEPTED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private int id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id")
    @JsonIgnoreProperties({"friends", "favoriteOrganizations", "dogs", "password",
                            "email", "phoneNumber", "address", "birthday", "latitude", "longitude"})
    private Owner sender;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receiver_id")
    @JsonIgnoreProperties({"friends", "favoriteOrganizations", "dogs", "password",
                            "email", "phoneNumber", "address", "birthday", "latitude", "longitude"})
    private Owner receiver;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public int getId()              { return id; }
    public Owner getSender()        { return sender; }
    public Owner getReceiver()      { return receiver; }
    public Status getStatus()       { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setSender(Owner sender)     { this.sender = sender; }
    public void setReceiver(Owner receiver) { this.receiver = receiver; }
    public void setStatus(Status status)    { this.status = status; }
}
