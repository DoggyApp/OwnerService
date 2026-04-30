package com.example.OwnerService.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private int id;

    @NotBlank(message = "Event title must not be blank")
    @Column(name = "event")
    private String event;

    @Column(name = "description")
    private String description;

    // Null when the event is offsite — use address field instead.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties({"location"})
    private Room room;

    // Populated only when room is null (offsite event).
    @Column(name = "address")
    private String address;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time")
    private LocalDateTime endTime;

    @ManyToMany
    @JoinTable(
        name = "event_attendees",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnoreProperties({"email", "organizationId", "organization", "password", "createdEvents"})
    private List<User> attendees = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "event_owner_attendees",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "owner_id")
    )
    private List<Owner> ownerAttendees = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "event_dogs",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "dog_id")
    )
    private List<Dog> dogs = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_user_id")
    @JsonIgnoreProperties({"organization", "password"})
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_creator_id")
    @JsonIgnoreProperties({"dogs", "friends", "favoriteOrganizations", "password"})
    private Owner ownerCreator;

    public int getId()                    { return id; }
    public String getEvent()              { return event; }
    public String getDescription()        { return description; }
    public Room getRoom()                 { return room; }
    public String getAddress()            { return address; }
    public LocalDateTime getStartTime()   { return startTime; }
    public LocalDateTime getEndTime()     { return endTime; }
    public List<User> getAttendees()      { return attendees; }
    public List<Owner> getOwnerAttendees(){ return ownerAttendees; }
    public List<Dog> getDogs()            { return dogs; }
    public User getCreator()              { return creator; }
    public Owner getOwnerCreator()        { return ownerCreator; }

    public String getResolvedAddress() {
        if (room == null) return address;
        if (room.getLocation() != null) return room.getLocation().getAddress();
        return null;
    }

    public void setEvent(String event)              { this.event = event; }
    public void setDescription(String description)  { this.description = description; }
    public void setRoom(Room room)                  { this.room = room; }
    public void setAddress(String address)          { this.address = address; }
    public void setStartTime(LocalDateTime t)       { this.startTime = t; }
    public void setEndTime(LocalDateTime t)         { this.endTime = t; }
    public void setAttendees(List<User> attendees)  { this.attendees = attendees; }
    public void setOwnerAttendees(List<Owner> o)    { this.ownerAttendees = o; }
    public void setDogs(List<Dog> dogs)             { this.dogs = dogs; }
    public void setCreator(User creator)            { this.creator = creator; }
    public void setOwnerCreator(Owner o)            { this.ownerCreator = o; }
}