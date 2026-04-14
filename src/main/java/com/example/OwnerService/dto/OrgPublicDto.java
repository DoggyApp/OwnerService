package com.example.OwnerService.dto;

import com.example.OwnerService.models.Organization;
import com.example.OwnerService.models.Review;
import com.example.OwnerService.models.Service;

import java.util.List;

public class OrgPublicDto {

    private int id;
    private String name;
    private String title;
    private List<Service> services;
    private List<Review> reviews;

    public static OrgPublicDto from(Organization org) {
        OrgPublicDto dto = new OrgPublicDto();
        dto.id       = org.getId();
        dto.name     = org.getName();
        dto.title    = org.getTitle();
        dto.services = org.getServices();
        dto.reviews  = org.getReviews();
        return dto;
    }

    public int getId()                  { return id; }
    public String getName()             { return name; }
    public String getTitle()            { return title; }
    public List<Service> getServices()  { return services; }
    public List<Review> getReviews()    { return reviews; }
}
