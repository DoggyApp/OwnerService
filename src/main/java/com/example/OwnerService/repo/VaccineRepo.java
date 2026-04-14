package com.example.OwnerService.repo;

import com.example.OwnerService.models.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VaccineRepo extends JpaRepository<Vaccine, Integer> {

    @Query("SELECT v FROM Vaccine v WHERE v.dog.id = :dogId")
    List<Vaccine> findByDogId(@Param("dogId") int dogId);

    @Query("SELECT v FROM Vaccine v WHERE v.id = :id AND v.dog.id = :dogId")
    Optional<Vaccine> findByIdAndDogId(@Param("id") int id, @Param("dogId") int dogId);
}
