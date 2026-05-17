package com.example.OwnerService.dto;

import com.example.OwnerService.models.Event;
import com.example.OwnerService.models.Location;
import com.example.OwnerService.models.Room;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EventPublicDto {

    private int id;
    private String event;
    private String description;
    private String address;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private RoomSummary room;
    private OwnerPublicDto ownerCreator;
    private List<OwnerPublicDto> ownerAttendees;
    private List<UserSummary> userAttendees;
    private List<DogPublicDto> dogs;

    public static EventPublicDto from(Event e) {
        EventPublicDto dto = new EventPublicDto();
        dto.id          = e.getId();
        dto.event       = e.getEvent();
        dto.description = e.getDescription();
        dto.startTime   = e.getStartTime();
        dto.endTime     = e.getEndTime();

        if (e.getRoom() != null) {
            dto.room = RoomSummary.from(e.getRoom());
        } else {
            dto.address = e.getAddress();
        }

        dto.ownerCreator   = e.getOwnerCreator() != null
                               ? OwnerPublicDto.forSearch(e.getOwnerCreator()) : null;
        dto.ownerAttendees = e.getOwnerAttendees().stream()
                               .map(OwnerPublicDto::forSearch)
                               .collect(Collectors.toList());
        dto.userAttendees  = e.getUserAttendees().stream()
                               .map(UserSummary::from)
                               .collect(Collectors.toList());
        dto.dogs           = e.getDogs().stream()
                               .map(DogPublicDto::forEvent)
                               .collect(Collectors.toList());
        return dto;
    }

    // ── Nested summaries ────────────────────────────────────────────────────

    public static class RoomSummary {
        private int id;
        private String name;
        private LocationSummary location;

        public static RoomSummary from(Room r) {
            RoomSummary s = new RoomSummary();
            s.id   = r.getId();
            s.name = r.getName();
            if (r.getLocation() != null) s.location = LocationSummary.from(r.getLocation());
            return s;
        }

        public int getId()                   { return id; }
        public String getName()              { return name; }
        public LocationSummary getLocation() { return location; }
    }

    public static class LocationSummary {
        private int id;
        private String name;
        private String address;

        public static LocationSummary from(Location l) {
            LocationSummary s = new LocationSummary();
            s.id      = l.getId();
            s.name    = l.getName();
            s.address = l.getAddress();
            return s;
        }

        public int getId()         { return id; }
        public String getName()    { return name; }
        public String getAddress() { return address; }
    }

    public static class UserSummary {
        private int id;
        private String firstName;
        private String lastName;

        public static UserSummary from(com.example.OwnerService.models.User u) {
            UserSummary s = new UserSummary();
            s.id        = u.getId();
            s.firstName = u.getFirstName();
            s.lastName  = u.getLastName();
            return s;
        }

        public int getId()           { return id; }
        public String getFirstName() { return firstName; }
        public String getLastName()  { return lastName; }
    }

    // ── Getters ─────────────────────────────────────────────────────────────

    public int getId()                              { return id; }
    public String getEvent()                        { return event; }
    public String getDescription()                  { return description; }
    public String getAddress()                      { return address; }
    public LocalDateTime getStartTime()             { return startTime; }
    public LocalDateTime getEndTime()               { return endTime; }
    public RoomSummary getRoom()                    { return room; }
    public OwnerPublicDto getOwnerCreator()         { return ownerCreator; }
    public List<OwnerPublicDto> getOwnerAttendees() { return ownerAttendees; }
    public List<UserSummary> getUserAttendees()     { return userAttendees; }
    public List<DogPublicDto> getDogs()             { return dogs; }
}
