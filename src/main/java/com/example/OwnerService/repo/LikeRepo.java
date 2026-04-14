package com.example.OwnerService.repo;

import com.example.OwnerService.models.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepo extends JpaRepository<Like, Integer> {

    @Query("SELECT l FROM Like l WHERE l.id = :id AND l.dog.id = :dogId")
    Optional<Like> findByIdAndDogId(@Param("id") int id, @Param("dogId") int dogId);
}
