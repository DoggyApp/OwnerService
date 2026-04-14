package com.example.OwnerService.repo;

import com.example.OwnerService.models.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NoteRepo extends JpaRepository<Note, Integer> {

    // Confirms the note belongs to the specified dog before returning it.
    // Prevents an owner from editing another dog's notes by doctoring the noteId.
    @Query("SELECT n FROM Note n WHERE n.id = :id AND n.dog.id = :dogId")
    Optional<Note> findByIdAndDogId(@Param("id") int id, @Param("dogId") int dogId);
}
