package com.example.OwnerService.dto;

import com.example.OwnerService.models.Alert;
import com.example.OwnerService.models.Dog;
import com.example.OwnerService.models.Like;
import com.example.OwnerService.models.Note;
import com.example.OwnerService.models.Vaccine;

import java.util.ArrayList;
import java.util.List;

public class DogPublicDto {

    private int id;
    private String name;
    private String breed;
    private String birthday;
    private String age;
    private int weight;
    private String image;
    private List<Alert> alerts;
    private List<Like> likes;
    private List<Note> notes;
    private List<Vaccine> vaccines;

    // Owner view: full dog profile including private alerts, likes, notes, and vaccines.
    public static DogPublicDto from(Dog dog) {
        DogPublicDto dto = new DogPublicDto();
        dto.id       = dog.getId();
        dto.name     = dog.getName();
        dto.breed    = dog.getBreed();
        dto.birthday = dog.getBirthday() != null ? dog.getBirthday().toString() : null;
        dto.age      = dog.getAge();
        dto.weight   = dog.getWeight();
        dto.image    = dog.getImage();
        dto.alerts   = new ArrayList<>(dog.getAlerts());
        dto.likes    = new ArrayList<>(dog.getLikes());
        dto.notes    = new ArrayList<>(dog.getNotes());
        dto.vaccines = new ArrayList<>(dog.getVaccines());
        return dto;
    }

    // Event view: public identity only — alerts, likes, and notes are private.
    public static DogPublicDto forEvent(Dog dog) {
        DogPublicDto dto = new DogPublicDto();
        dto.id     = dog.getId();
        dto.name   = dog.getName();
        dto.breed  = dog.getBreed();
        dto.age    = dog.getAge();
        dto.weight = dog.getWeight();
        dto.image  = dog.getImage();
        return dto;
    }

    public int getId()                   { return id; }
    public String getName()              { return name; }
    public String getBreed()             { return breed; }
    public String getBirthday()          { return birthday; }
    public String getAge()               { return age; }
    public int getWeight()               { return weight; }
    public String getImage()             { return image; }
    public List<Alert> getAlerts()       { return alerts; }
    public List<Like> getLikes()         { return likes; }
    public List<Note> getNotes()         { return notes; }
    public List<Vaccine> getVaccines()   { return vaccines; }
}
