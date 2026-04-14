package com.example.OwnerService.repo;

import com.example.OwnerService.models.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRequestRepo extends JpaRepository<FriendRequest, Integer> {

    // Requests this owner sent
    List<FriendRequest> findBySenderId(int senderId);

    // Requests waiting for this owner to respond
    List<FriendRequest> findByReceiverIdAndStatus(int receiverId, FriendRequest.Status status);

    // Check for an existing request in either direction
    Optional<FriendRequest> findBySenderIdAndReceiverId(int senderId, int receiverId);

    boolean existsBySenderIdAndReceiverId(int senderId, int receiverId);
}