package com.example.OwnerService.repo;

import com.example.OwnerService.models.EventInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventInvitationRepo extends JpaRepository<EventInvitation, Integer> {

    // All pending invitations waiting for this owner to respond to
    List<EventInvitation> findByRecipientId(int recipientId);

    // Prevent duplicate invitations to the same event
    boolean existsByEventIdAndRecipientId(int eventId, int recipientId);

    // All pending invitations sent by a specific owner for a specific event
    List<EventInvitation> findByEventIdAndSenderId(int eventId, int senderId);
}
