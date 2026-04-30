package com.example.OwnerService.repo;

import com.example.OwnerService.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepo extends JpaRepository<Review, Integer> {
    List<Review> findByOrganizationId(int orgId);
    java.util.Optional<Review> findByIdAndOwnerId(int id, int ownerId);
}