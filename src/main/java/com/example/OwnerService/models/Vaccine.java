package com.example.OwnerService.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "vaccines")
public class Vaccine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vaccine_id")
    private int id;

    @Column(name = "vaccine_name")
    private String name;

    @Column(name = "vaccinated_date")
    private LocalDate vaccinatedDate;

    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    @Column(name = "standard")
    private Boolean standard;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dog_id")
    private Dog dog;

    public int getId()                   { return id; }
    public String getName()              { return name; }
    public LocalDate getVaccinatedDate() { return vaccinatedDate; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public Boolean isStandard()          { return standard; }

    public void setName(String name)                  { this.name = name; }
    public void setVaccinatedDate(LocalDate date)     { this.vaccinatedDate = date; }
    public void setExpirationDate(LocalDate date)     { this.expirationDate = date; }
    public void setStandard(Boolean standard)         { this.standard = standard; }
    public void setDog(Dog dog)                       { this.dog = dog; }

    // Matches this vaccine's name against the StandardVaccine enum and sets
    // expirationDate and standard flag accordingly. No-op if no match is found.
    public void applyStandardExpiration() {
        if (this.name == null || this.vaccinatedDate == null) {
            this.standard = false;
            return;
        }
        for (StandardVaccine sv : StandardVaccine.values()) {
            if (sv.displayName.equalsIgnoreCase(this.name)) {
                this.expirationDate = this.vaccinatedDate.plusYears(sv.expiresInYears);
                this.standard = true;
                return;
            }
        }
        this.standard = false;
    }
}
