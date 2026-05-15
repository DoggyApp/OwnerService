package com.example.OwnerService.dto;

import com.example.OwnerService.models.Event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EventPublicDto {

    private int id;
    private String title;
    private String description;
    private String address;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private OwnerPublicDto creator;
    private List<OwnerPublicDto> ownerAttendees;
    private List<String> userAttendees;
    private List<DogPublicDto> dogs;

    public static EventPublicDto from(Event event) {
        EventPublicDto dto = new EventPublicDto();
        dto.id             = event.getId();
        dto.title          = event.getEvent();
        dto.description    = event.getDescription();
        dto.address        = event.getResolvedAddress();
        dto.startTime      = event.getStartTime();
        dto.endTime        = event.getEndTime();
        dto.creator        = event.getOwnerCreator() != null
                               ? OwnerPublicDto.forSearch(event.getOwnerCreator())
                               : null;
        dto.ownerAttendees = event.getOwnerAttendees().stream()
                               .map(OwnerPublicDto::forSearch)
                               .collect(Collectors.toList());
        dto.userAttendees  = event.getAttendees().stream()
                               .map(u -> u.getFirstName() + " " + u.getLastName())
                               .collect(Collectors.toList());
        dto.dogs           = event.getDogs().stream()
                               .map(DogPublicDto::forEvent)
                               .collect(Collectors.toList());
        return dto;
    }

    public int getId()                              { return id; }
    public String getTitle()                        { return title; }
    public String getDescription()                  { return description; }
    public String getAddress()                      { return address; }
    public LocalDateTime getStartTime()             { return startTime; }
    public LocalDateTime getEndTime()               { return endTime; }
    public OwnerPublicDto getCreator()              { return creator; }
    public List<OwnerPublicDto> getOwnerAttendees() { return ownerAttendees; }
    public List<String> getUserAttendees()          { return userAttendees; }
    public List<DogPublicDto> getDogs()             { return dogs; }
}