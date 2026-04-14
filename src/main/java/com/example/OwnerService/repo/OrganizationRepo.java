package com.example.OwnerService.repo;

import com.example.OwnerService.models.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRepo extends JpaRepository<Organization, Integer> {

    List<Organization> findByNameContainingIgnoreCase(String name);

    @Query("SELECT DISTINCT o FROM Organization o JOIN o.services s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Organization> findByServiceName(@Param("name") String name);
}
