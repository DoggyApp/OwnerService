package com.example.OwnerService.dto;

import com.example.OwnerService.models.Owner;

import java.util.List;
import java.util.stream.Collectors;

public class OwnerPublicDto {

    private String firstName;
    private String lastName;
    private String handle;
    private List<DogPublicDto> dogs;
    private List<OwnerPublicDto> friends;
    private List<OrgPublicDto> favoriteOrganizations;

    // Non-friend / search result: name and handle only.
    public static OwnerPublicDto forSearch(Owner owner) {
        OwnerPublicDto dto = new OwnerPublicDto();
        dto.firstName = owner.getFirstName();
        dto.lastName  = owner.getLastName();
        dto.handle    = owner.getHandle();
        return dto;
    }

    // Friend view: name and handle plus dogs (with alerts/likes/notes), friends (shallow), and favorite orgs.
    public static OwnerPublicDto forFriend(Owner owner) {
        OwnerPublicDto dto = new OwnerPublicDto();
        dto.firstName = owner.getFirstName();
        dto.lastName  = owner.getLastName();
        dto.handle    = owner.getHandle();
        dto.dogs = owner.getDogs().stream()
            .map(DogPublicDto::from)
            .collect(Collectors.toList());
        dto.friends = owner.getFriends().stream()
            .map(OwnerPublicDto::forSearch)
            .collect(Collectors.toList());
        dto.favoriteOrganizations = owner.getFavoriteOrganizations().stream()
            .map(OrgPublicDto::from)
            .collect(Collectors.toList());
        return dto;
    }

    public String getFirstName()                            { return firstName; }
    public String getLastName()                             { return lastName; }
    public String getHandle()                               { return handle; }
    public List<DogPublicDto> getDogs()                     { return dogs; }
    public List<OwnerPublicDto> getFriends()                { return friends; }
    public List<OrgPublicDto> getFavoriteOrganizations()    { return favoriteOrganizations; }
}