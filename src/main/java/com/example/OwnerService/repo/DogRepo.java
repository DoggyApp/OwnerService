package com.example.OwnerService.repo;

import com.example.OwnerService.models.Dog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DogRepo extends JpaRepository<Dog, Integer> {
    List<Dog> findByOwnerId(int ownerId);
}