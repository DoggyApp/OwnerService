package com.example.OwnerService.dto;

import com.example.OwnerService.models.Alert;
import com.example.OwnerService.models.Dog;
import com.example.OwnerService.models.Like;
import com.example.OwnerService.models.Note;

import java.util.List;

public class DogPublicDto {

    private int id;
    private String name;
    private String breed;
    private String age;
    private int weight;
    private String image;
    private List<Alert> alerts;
    private List<Like> likes;
    private List<Note> notes;

    public static DogPublicDto from(Dog dog) {
        DogPublicDto dto = new DogPublicDto();
        dto.id     = dog.getId();
        dto.name   = dog.getName();
        dto.breed  = dog.getBreed();
        dto.age    = dog.getAge();
        dto.weight = dog.getWeight();
        dto.image  = dog.getImage();
        dto.alerts = dog.getAlerts();
        dto.likes  = dog.getLikes();
        dto.notes  = dog.getNotes();
        return dto;
    }

    public int getId()              { return id; }
    public String getName()         { return name; }
    public String getBreed()        { return breed; }
    public String getAge()             { return age; }
    public int getWeight()          { return weight; }
    public String getImage()        { return image; }
    public List<Alert> getAlerts()  { return alerts; }
    public List<Like> getLikes()    { return likes; }
    public List<Note> getNotes()    { return notes; }
}
