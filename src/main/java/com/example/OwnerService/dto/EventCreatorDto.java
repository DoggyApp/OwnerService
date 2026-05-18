package com.example.OwnerService.dto;

import com.example.OwnerService.models.Owner;

public class EventCreatorDto {

    private int id;
    private String firstName;
    private String lastName;

    public static EventCreatorDto from(Owner owner) {
        EventCreatorDto dto = new EventCreatorDto();
        dto.id        = owner.getId();
        dto.firstName = owner.getFirstName();
        dto.lastName  = owner.getLastName();
        return dto;
    }

    public int getId()           { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
}
