package com.example.OwnerService.repo;

import com.example.OwnerService.models.RegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistrationRequestRepo extends JpaRepository<RegistrationRequest, Integer> {

    // All requests sent by this owner
    List<RegistrationRequest> findByOwnerId(int ownerId);

    // Check for an existing request for the same dog+org pair
    boolean existsByDogIdAndOrganizationId(int dogId, int organizationId);
}
