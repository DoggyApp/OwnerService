package com.example.OwnerService.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private int id;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(name = "rating")
    private Integer rating;

    @Column(name = "comment")
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    @JsonIgnoreProperties({"dogs", "friends", "favoriteOrganizations", "password",
                            "email", "address", "birthday", "latitude", "longitude", "phoneNumber"})
    private Owner owner;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    public int getId()                    { return id; }
    public Integer getRating()             { return rating; }
    public String getComment()            { return comment; }
    public Owner getOwner()               { return owner; }
    public Organization getOrganization() { return organization; }

    public void setRating(Integer rating)       { this.rating = rating; }
    public void setComment(String comment)     { this.comment = comment; }
    public void setOwner(Owner owner)          { this.owner = owner; }
    public void setOrganization(Organization o){ this.organization = o; }
}
