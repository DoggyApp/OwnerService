package com.example.OwnerService.repo;

import com.example.OwnerService.models.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OwnerRepo extends JpaRepository<Owner, Integer> {
    Optional<Owner> findByHandle(String handle);
    Optional<Owner> findByEmail(String email);
    boolean existsByHandle(String handle);
    boolean existsByEmail(String email);

    // Direct join-table check — does not load the full friends list.
    @Query("SELECT COUNT(f) > 0 FROM Owner o JOIN o.friends f WHERE o.id = :ownerId AND f.id = :friendId")
    boolean areFriends(@Param("ownerId") int ownerId, @Param("friendId") int friendId);

    @Query("SELECT f FROM Owner o JOIN o.friends f WHERE o.id = :ownerId AND (LOWER(f.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(f.lastName) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Owner> searchFriendsByName(@Param("ownerId") int ownerId, @Param("query") String query);
}