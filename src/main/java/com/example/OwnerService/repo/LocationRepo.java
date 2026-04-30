package com.example.OwnerService.repo;

import com.example.OwnerService.models.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepo extends JpaRepository<Location, Integer> {
    List<Location> findByOrganizationId(int orgId);

    // Returns all locations within :miles of (:lat, :lng) using the Haversine formula.
    // 3958.8 = Earth's mean radius in miles.
    @Query(value = """
        SELECT * FROM locations
        WHERE latitude IS NOT NULL AND longitude IS NOT NULL
        AND (3958.8 * acos(
            LEAST(1.0,
                cos(radians(:lat)) * cos(radians(latitude)) *
                cos(radians(longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(latitude))
            )
        )) <= :miles
        """, nativeQuery = true)
    List<Location> findWithinMiles(@Param("lat") double lat,
                                   @Param("lng") double lng,
                                   @Param("miles") double miles);
}