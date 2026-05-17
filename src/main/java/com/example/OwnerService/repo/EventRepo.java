package com.example.OwnerService.repo;

import com.example.OwnerService.models.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepo extends JpaRepository<Event, Integer> {

    @Query("SELECT e FROM Event e JOIN e.ownerAttendees a WHERE a.id = :ownerId")
    List<Event> findByOwnerAttendeeId(@Param("ownerId") int ownerId);

    @Query("SELECT e FROM Event e WHERE e.ownerCreator.id = :ownerId")
    List<Event> findByOwnerCreatorId(@Param("ownerId") int ownerId);

    @Query("SELECT e FROM Event e JOIN e.dogs d WHERE d.id = :dogId")
    List<Event> findByDogId(@Param("dogId") int dogId);

    // Returns onsite events (with a room/location) within :miles of (:lat, :lng).
    @Query(value = """
        SELECT DISTINCT e.* FROM events e
        JOIN rooms r ON e.room_id = r.room_id
        JOIN locations l ON r.location_id = l.location_id
        WHERE l.latitude IS NOT NULL AND l.longitude IS NOT NULL
        AND (3958.8 * acos(
            LEAST(1.0,
                cos(radians(:lat)) * cos(radians(l.latitude)) *
                cos(radians(l.longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(l.latitude))
            )
        )) <= :miles
        """, nativeQuery = true)
    List<Event> findWithinMiles(@Param("lat") double lat,
                                @Param("lng") double lng,
                                @Param("miles") double miles);
}