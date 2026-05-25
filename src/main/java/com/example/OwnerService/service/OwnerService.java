package com.example.OwnerService.service;

import com.example.OwnerService.dto.DogPublicDto;
import com.example.OwnerService.dto.EventPublicDto;
import com.example.OwnerService.dto.OrgPublicDto;
import com.example.OwnerService.dto.OwnerPublicDto;
import com.example.OwnerService.models.*;
import com.example.OwnerService.repo.*;
import com.example.OwnerService.models.EventInvitation;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OwnerService {

    private final OwnerRepo ownerRepo;
    private final DogRepo dogRepo;
    private final NoteRepo noteRepo;
    private final AlertRepo alertRepo;
    private final LikeRepo likeRepo;
    private final VaccineRepo vaccineRepo;
    private final EventRepo eventRepo;
    private final OrganizationRepo organizationRepo;
    private final ReviewRepo reviewRepo;
    private final FriendRequestRepo friendRequestRepo;
    private final RegistrationRequestRepo registrationRequestRepo;
    private final ServiceRepo serviceRepo;
    private final EventInvitationRepo invitationRepo;
    private final LocationRepo locationRepo;
    private final UserRepo userRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    public OwnerService(OwnerRepo ownerRepo, DogRepo dogRepo,
                        NoteRepo noteRepo, AlertRepo alertRepo,
                        LikeRepo likeRepo, VaccineRepo vaccineRepo,
                        EventRepo eventRepo, OrganizationRepo organizationRepo,
                        ReviewRepo reviewRepo, FriendRequestRepo friendRequestRepo,
                        RegistrationRequestRepo registrationRequestRepo,
                        ServiceRepo serviceRepo, EventInvitationRepo invitationRepo,
                        LocationRepo locationRepo, UserRepo userRepo,
                        BCryptPasswordEncoder passwordEncoder) {
        this.ownerRepo = ownerRepo;
        this.dogRepo = dogRepo;
        this.noteRepo = noteRepo;
        this.alertRepo = alertRepo;
        this.likeRepo = likeRepo;
        this.vaccineRepo = vaccineRepo;
        this.eventRepo = eventRepo;
        this.organizationRepo = organizationRepo;
        this.reviewRepo = reviewRepo;
        this.friendRequestRepo = friendRequestRepo;
        this.registrationRequestRepo = registrationRequestRepo;
        this.serviceRepo = serviceRepo;
        this.invitationRepo = invitationRepo;
        this.locationRepo = locationRepo;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    @Transactional
    public Owner register(Owner owner) {
        if (isBlank(owner.getFirstName()))   throw new IllegalArgumentException("First name is required");
        if (isBlank(owner.getLastName()))    throw new IllegalArgumentException("Last name is required");
        if (isBlank(owner.getHandle()))      throw new IllegalArgumentException("Handle is required");
        if (isBlank(owner.getEmail()))       throw new IllegalArgumentException("Email is required");
        if (isBlank(owner.getPassword()))    throw new IllegalArgumentException("Password is required");
        if (isBlank(owner.getPhoneNumber())) throw new IllegalArgumentException("Phone number is required");
        if (isBlank(owner.getAddress()))     throw new IllegalArgumentException("Address is required");
        if (owner.getBirthday() == null)     throw new IllegalArgumentException("Birthday is required");
        if (owner.getLatitude() == null)     throw new IllegalArgumentException("Latitude is required");
        if (owner.getLongitude() == null)    throw new IllegalArgumentException("Longitude is required");

        if (ownerRepo.existsByHandle(owner.getHandle()))
            throw new IllegalStateException("Handle already taken");
        if (ownerRepo.existsByEmail(owner.getEmail()))
            throw new IllegalStateException("Email already registered");

        owner.setPassword(passwordEncoder.encode(owner.getPassword()));
        return ownerRepo.save(owner);
    }

    public boolean isHandleTaken(String handle) {
        return ownerRepo.existsByHandle(handle);
    }

    @Transactional(readOnly = true)
    public Owner authenticateByEmail(String email, String rawPassword) {
        Owner owner = ownerRepo.findByEmail(email)
            .orElseThrow(() -> new NoSuchElementException("Invalid credentials"));
        if (!passwordEncoder.matches(rawPassword, owner.getPassword())) {
            throw new SecurityException("Invalid credentials");
        }
        owner.getDogs().size();
        owner.getFriends().size();
        owner.getFavoriteOrganizations().size();
        return owner;
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Owner getById(int id) {
        Owner owner = ownerRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Owner not found"));
        owner.getDogs().size();
        owner.getFriends().size();
        owner.getFavoriteOrganizations().size();
        return owner;
    }

    @Transactional
    public Owner update(int id, Owner updates) {
        Owner owner = getById(id);
        if (updates.getFirstName() != null)   owner.setFirstName(updates.getFirstName());
        if (updates.getLastName() != null)    owner.setLastName(updates.getLastName());
        if (updates.getEmail() != null) {
            if (!updates.getEmail().equals(owner.getEmail()) && ownerRepo.existsByEmail(updates.getEmail()))
                throw new IllegalStateException("Email already registered");
            owner.setEmail(updates.getEmail());
        }
        if (updates.getPhoneNumber() != null) owner.setPhoneNumber(updates.getPhoneNumber());
        if (updates.getAddress() != null)     owner.setAddress(updates.getAddress());
        if (updates.getBirthday() != null)    owner.setBirthday(updates.getBirthday());
        return ownerRepo.save(owner);
    }

    @Transactional
    public void changePassword(int id, String oldPassword, String newPassword) {
        if (isBlank(newPassword)) throw new IllegalArgumentException("New password is required");
        Owner owner = getById(id);
        if (!passwordEncoder.matches(oldPassword, owner.getPassword()))
            throw new SecurityException("Current password is incorrect");
        owner.setPassword(passwordEncoder.encode(newPassword));
        ownerRepo.save(owner);
    }

    // ── Search ────────────────────────────────────────────────────────────────

    // Returns minimal public info — enough to identify and send a friend request.
    // Only firstName, lastName, and handle are exposed; all PII is excluded.
    @Transactional(readOnly = true)
    public OwnerPublicDto findByHandleForSearch(String handle) {
        Owner found = ownerRepo.findByHandle(handle)
            .orElseThrow(() -> new NoSuchElementException("Owner not found"));
        return OwnerPublicDto.forSearch(found);
    }

    // ── Dogs ──────────────────────────────────────────────────────────────────

    public List<Dog> getDogsByOwner(int ownerId) {
        return dogRepo.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public DogPublicDto getDogForOwner(int ownerId, int dogId) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        dog.getAlerts().size();
        dog.getLikes().size();
        dog.getNotes().size();
        dog.getVaccines().size();
        return DogPublicDto.from(dog);
    }

    @Transactional
    public DogPublicDto updateDog(int ownerId, int dogId, Dog updates) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        if (updates.getName() != null)     dog.setName(updates.getName());
        if (updates.getBreed() != null)    dog.setBreed(updates.getBreed());
        if (updates.getBirthday() != null) dog.setBirthday(updates.getBirthday());
        if (updates.getWeight() != 0)      dog.setWeight(updates.getWeight());
        if (updates.getImage() != null)    dog.setImage(updates.getImage());
        dogRepo.save(dog);
        dog.getAlerts().size();
        dog.getLikes().size();
        dog.getNotes().size();
        dog.getVaccines().size();
        return DogPublicDto.from(dog);
    }

    // Deletes a dog and all its cascaded data (notes, alerts, likes, vaccines).
    @Transactional
    public void deleteDog(int ownerId, int dogId) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        dogRepo.delete(dog);
    }

    // ── Notes ─────────────────────────────────────────────────────────────────

    @Transactional
    public Note addNote(int ownerId, int dogId, String text) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        Note note = new Note();
        note.setNote(text);
        note.setDog(dog);
        return noteRepo.save(note);
    }

    @Transactional
    public Note updateNote(int ownerId, int dogId, int noteId, String text) {
        verifyDogOwnership(ownerId, dogId);
        Note note = noteRepo.findByIdAndDogId(noteId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Note not found"));
        note.setNote(text);
        return noteRepo.save(note);
    }

    @Transactional
    public void deleteNote(int ownerId, int dogId, int noteId) {
        verifyDogOwnership(ownerId, dogId);
        Note note = noteRepo.findByIdAndDogId(noteId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Note not found"));
        noteRepo.delete(note);
    }

    // ── Alerts ────────────────────────────────────────────────────────────────

    @Transactional
    public Alert addAlert(int ownerId, int dogId, String text) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        Alert alert = new Alert();
        alert.setAlert(text);
        alert.setDog(dog);
        return alertRepo.save(alert);
    }

    @Transactional
    public Alert updateAlert(int ownerId, int dogId, int alertId, String text) {
        verifyDogOwnership(ownerId, dogId);
        Alert alert = alertRepo.findByIdAndDogId(alertId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Alert not found"));
        alert.setAlert(text);
        return alertRepo.save(alert);
    }

    @Transactional
    public void deleteAlert(int ownerId, int dogId, int alertId) {
        verifyDogOwnership(ownerId, dogId);
        Alert alert = alertRepo.findByIdAndDogId(alertId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Alert not found"));
        alertRepo.delete(alert);
    }

    // ── Likes ─────────────────────────────────────────────────────────────────

    @Transactional
    public Like addLike(int ownerId, int dogId, String text) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        Like like = new Like();
        like.setLike(text);
        like.setDog(dog);
        return likeRepo.save(like);
    }

    @Transactional
    public Like updateLike(int ownerId, int dogId, int likeId, String text) {
        verifyDogOwnership(ownerId, dogId);
        Like like = likeRepo.findByIdAndDogId(likeId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Like not found"));
        like.setLike(text);
        return likeRepo.save(like);
    }

    @Transactional
    public void deleteLike(int ownerId, int dogId, int likeId) {
        verifyDogOwnership(ownerId, dogId);
        Like like = likeRepo.findByIdAndDogId(likeId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Like not found"));
        likeRepo.delete(like);
    }

    // ── Vaccines ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Vaccine> getVaccines(int ownerId, int dogId) {
        verifyDogOwnership(ownerId, dogId);
        return vaccineRepo.findByDogId(dogId);
    }

    // Sets vaccinatedDate to today and expiration to one year from today.
    @Transactional
    public Vaccine renewVaccine(int ownerId, int dogId, int vaccineId) {
        verifyDogOwnership(ownerId, dogId);
        Vaccine vaccine = vaccineRepo.findByIdAndDogId(vaccineId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Vaccine not found"));
        LocalDate today = LocalDate.now();
        vaccine.setVaccinatedDate(today);
        vaccine.setExpirationDate(today.plusYears(1));
        return vaccineRepo.save(vaccine);
    }

    // Sets a specific past or future vaccinatedDate; expiration is one year out.
    @Transactional
    public Vaccine setVaccinationDate(int ownerId, int dogId, int vaccineId, LocalDate date) {
        verifyDogOwnership(ownerId, dogId);
        Vaccine vaccine = vaccineRepo.findByIdAndDogId(vaccineId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Vaccine not found"));
        vaccine.setVaccinatedDate(date);
        vaccine.setExpirationDate(date.plusYears(1));
        return vaccineRepo.save(vaccine);
    }

    @Transactional
    public Vaccine addCustomVaccine(int ownerId, int dogId, Vaccine incoming) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        incoming.applyStandardExpiration();
        incoming.setDog(dog);
        return vaccineRepo.save(incoming);
    }

    @Transactional
    public void deleteVaccine(int ownerId, int dogId, int vaccineId) {
        verifyDogOwnership(ownerId, dogId);
        Vaccine vaccine = vaccineRepo.findByIdAndDogId(vaccineId, dogId)
            .orElseThrow(() -> new NoSuchElementException("Vaccine not found"));
        vaccineRepo.delete(vaccine);
    }

    // ── Security helper ───────────────────────────────────────────────────────

    // Central ownership check reused by every dog-related operation.
    // Throws SecurityException if the dog does not belong to the session owner —
    // a doctored dogId in the URL cannot bypass this because it checks the DB directly.
    private Dog verifyDogOwnership(int ownerId, int dogId) {
        Dog dog = dogRepo.findById(dogId)
            .orElseThrow(() -> new NoSuchElementException("Dog not found"));
        if (dog.getOwner() == null || dog.getOwner().getId() != ownerId)
            throw new SecurityException("This dog does not belong to you");
        return dog;
    }

    // Creates a dog under the session owner. Vaccines arrive inline in the dog body;
    // each one calls applyStandardExpiration() to set its expiration from the enum.
    @Transactional
    public Dog addDog(int ownerId, Dog dog) {
        Owner owner = getById(ownerId);
        dog.setOwner(owner);

        for (Vaccine v : dog.getVaccines()) {
            if (v.getVaccinatedDate() != null) v.applyStandardExpiration();
            v.setDog(dog);
        }

        return dogRepo.save(dog);
    }

    // ── Events ────────────────────────────────────────────────────────────────

    // Returns only events where this owner is attending or is the creator.
    // Collections are force-initialized inside the transaction so the DTO
    // mapper can access them before the Hibernate session closes.
    @Transactional(readOnly = true)
    public List<EventPublicDto> getOwnEvents(int ownerId) {
        List<Event> asAttendee = eventRepo.findByOwnerAttendeeId(ownerId);
        List<Event> asCreator  = eventRepo.findByOwnerCreatorId(ownerId);
        Set<Integer> seen = new HashSet<>();
        List<Event> all   = new ArrayList<>();
        for (Event e : asAttendee) { if (seen.add(e.getId())) all.add(e); }
        for (Event e : asCreator)  { if (seen.add(e.getId())) all.add(e); }
        all.forEach(e -> {
            e.getUserAttendees().size();
            e.getOwnerAttendees().size();
            e.getDogs().size();
        });
        return all.stream().map(EventPublicDto::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EventPublicDto> getEventsByDog(int ownerId, int dogId) {
        verifyDogOwnership(ownerId, dogId);
        List<Event> events = eventRepo.findByDogId(dogId);
        events.forEach(e -> {
            e.getUserAttendees().size();
            e.getOwnerAttendees().size();
            e.getDogs().size();
        });
        return events.stream().map(EventPublicDto::from).collect(Collectors.toList());
    }

    @Transactional
    public Event createEvent(Event event, int ownerId) {
        Owner owner = getById(ownerId);
        event.setOwnerCreator(owner);
        return eventRepo.save(event);
    }

    @Transactional
    public EventPublicDto editEvent(int eventId, int ownerId, Event updates) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (event.getOwnerCreator() == null || event.getOwnerCreator().getId() != ownerId)
            throw new SecurityException("You can only edit events you created");
        if (updates.getEvent() != null)       event.setEvent(updates.getEvent());
        if (updates.getDescription() != null) event.setDescription(updates.getDescription());
        if (updates.getStartTime() != null)   event.setStartTime(updates.getStartTime());
        if (updates.getEndTime() != null)     event.setEndTime(updates.getEndTime());
        if (updates.getAddress() != null)     event.setAddress(updates.getAddress());
        eventRepo.save(event);
        event.getUserAttendees().size();
        event.getOwnerAttendees().size();
        event.getDogs().size();
        return EventPublicDto.from(event);
    }

    @Transactional
    public void deleteEvent(int eventId, int ownerId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (event.getOwnerCreator() == null || event.getOwnerCreator().getId() != ownerId)
            throw new SecurityException("You can only delete events you created");
        eventRepo.delete(event);
    }

    private void attendEvent(int ownerId, int eventId) {
        Owner owner = getById(ownerId);
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        boolean alreadyAttending = event.getOwnerAttendees().stream().anyMatch(o -> o.getId() == ownerId);
        if (alreadyAttending) return;
        event.getOwnerAttendees().add(owner);
        eventRepo.save(event);
    }

    @Transactional
    public void leaveEvent(int ownerId, int eventId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        event.getOwnerAttendees().removeIf(o -> o.getId() == ownerId);
        eventRepo.save(event);
    }

    // Any attendee or creator can add one of their own dogs to the event.
    @Transactional
    public void addDogToEvent(int ownerId, int eventId, int dogId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        boolean isAttendee = event.getOwnerAttendees().stream().anyMatch(o -> o.getId() == ownerId);
        boolean isCreator  = event.getOwnerCreator() != null && event.getOwnerCreator().getId() == ownerId;
        if (!isAttendee && !isCreator)
            throw new SecurityException("You must be attending this event to add a dog");
        Dog dog = dogRepo.findById(dogId)
            .orElseThrow(() -> new NoSuchElementException("Dog not found"));
        if (dog.getOwner() == null || dog.getOwner().getId() != ownerId)
            throw new SecurityException("You can only add your own dogs to an event");
        boolean alreadyPresent = event.getDogs().stream().anyMatch(d -> d.getId() == dogId);
        if (!alreadyPresent) {
            event.getDogs().add(dog);
            eventRepo.save(event);
        }
    }

    @Transactional
    public void removeDogFromEvent(int ownerId, int eventId, int dogId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        boolean isAttendee = event.getOwnerAttendees().stream().anyMatch(o -> o.getId() == ownerId);
        boolean isCreator  = event.getOwnerCreator() != null && event.getOwnerCreator().getId() == ownerId;
        if (!isAttendee && !isCreator) throw new SecurityException("Not authorized for this event");
        Dog dog = dogRepo.findById(dogId)
            .orElseThrow(() -> new NoSuchElementException("Dog not found"));
        if (dog.getOwner() == null || dog.getOwner().getId() != ownerId)
            throw new SecurityException("You can only remove your own dogs from an event");
        event.getDogs().removeIf(d -> d.getId() == dogId);
        eventRepo.save(event);
    }

    // ── User Attendees ────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<User> getUserAttendees(int eventId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        return event.getUserAttendees();
    }

    // ── Friends ───────────────────────────────────────────────────────────────

    // Returns friends with PII excluded. Dogs (with alerts/likes/notes), favorite orgs,
    // and friends-of-friends (name + handle only) are visible.
    @Transactional(readOnly = true)
    public List<OwnerPublicDto> getFriendsScrubbed(int ownerId) {
        Owner owner = getById(ownerId);
        return owner.getFriends().stream()
            .map(OwnerPublicDto::forFriend)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OwnerPublicDto> searchFriends(int ownerId, String query) {
        return ownerRepo.searchFriendsByName(ownerId, query)
                .stream().map(OwnerPublicDto::forSearch).collect(Collectors.toList());
    }

    @Transactional
    public void removeFriend(int ownerId, int friendId) {
        Owner owner  = getById(ownerId);
        Owner friend = getById(friendId);
        owner.getFriends().removeIf(f -> f.getId() == friendId);
        friend.getFriends().removeIf(f -> f.getId() == ownerId);
        ownerRepo.save(owner);
        ownerRepo.save(friend);
    }

    @Transactional
    public FriendRequest sendFriendRequestByHandle(int senderId, String handle) {
        Owner target = ownerRepo.findByHandle(handle)
            .orElseThrow(() -> new NoSuchElementException("Owner not found"));
        return sendFriendRequest(senderId, target.getId());
    }

    @Transactional
    public void removeFriendByHandle(int ownerId, String handle) {
        Owner friend = ownerRepo.findByHandle(handle)
            .orElseThrow(() -> new NoSuchElementException("Owner not found"));
        removeFriend(ownerId, friend.getId());
    }

    // ── Friend Requests ───────────────────────────────────────────────────────

    @Transactional
    public FriendRequest sendFriendRequest(int senderId, int receiverId) {
        if (senderId == receiverId)
            throw new IllegalArgumentException("Cannot send a request to yourself");
        if (friendRequestRepo.existsBySenderIdAndReceiverId(senderId, receiverId) ||
            friendRequestRepo.existsBySenderIdAndReceiverId(receiverId, senderId))
            throw new IllegalStateException("Friend request already exists");

        Owner sender = getById(senderId);
        if (sender.getFriends().stream().anyMatch(f -> f.getId() == receiverId))
            throw new IllegalStateException("Already friends");

        Owner receiver = getById(receiverId);
        FriendRequest req = new FriendRequest();
        req.setSender(sender);
        req.setReceiver(receiver);
        return friendRequestRepo.save(req);
    }

    public List<FriendRequest> getSentRequests(int ownerId) {
        return friendRequestRepo.findBySenderId(ownerId);
    }

    public List<FriendRequest> getPendingRequests(int ownerId) {
        return friendRequestRepo.findByReceiverIdAndStatus(ownerId, FriendRequest.Status.PENDING);
    }

    @Transactional
    public void acceptFriendRequest(int requestId, int receiverId) {
        FriendRequest req = friendRequestRepo.findById(requestId)
            .orElseThrow(() -> new NoSuchElementException("Request not found"));
        if (req.getReceiver().getId() != receiverId)
            throw new SecurityException("Not your request");
        if (req.getStatus() != FriendRequest.Status.PENDING)
            throw new IllegalStateException("Request already resolved");
        req.setStatus(FriendRequest.Status.ACCEPTED);
        friendRequestRepo.save(req);
        addFriend(req.getSender().getId(), req.getReceiver().getId());
    }

    @Transactional
    public void rejectFriendRequest(int requestId, int receiverId) {
        FriendRequest req = friendRequestRepo.findById(requestId)
            .orElseThrow(() -> new NoSuchElementException("Request not found"));
        if (req.getReceiver().getId() != receiverId)
            throw new SecurityException("Not your request");
        if (req.getStatus() != FriendRequest.Status.PENDING)
            throw new IllegalStateException("Request already resolved");
        req.setStatus(FriendRequest.Status.REJECTED);
        friendRequestRepo.save(req);
    }

    private void addFriend(int ownerId, int friendId) {
        Owner owner  = getById(ownerId);
        Owner friend = getById(friendId);
        if (owner.getFriends().stream().anyMatch(f -> f.getId() == friendId)) return;
        owner.getFriends().add(friend);
        friend.getFriends().add(owner);
        ownerRepo.save(owner);
        ownerRepo.save(friend);
    }

    // ── Favorite Organizations ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<OrgPublicDto> getFavoriteOrgsScrubbed(int ownerId) {
        Owner owner = getById(ownerId);
        return owner.getFavoriteOrganizations().stream()
            .map(OrgPublicDto::from)
            .collect(Collectors.toList());
    }

    @Transactional
    public void addFavoriteOrganization(int ownerId, int orgId) {
        Owner owner = getById(ownerId);
        if (owner.getFavoriteOrganizations().stream().anyMatch(o -> o.getId() == orgId)) return;
        Organization org = organizationRepo.findById(orgId)
            .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        owner.getFavoriteOrganizations().add(org);
        ownerRepo.save(owner);
    }

    @Transactional
    public void removeFavoriteOrganization(int ownerId, int orgId) {
        Owner owner = getById(ownerId);
        owner.getFavoriteOrganizations().removeIf(o -> o.getId() == orgId);
        ownerRepo.save(owner);
    }

    // ── Organizations (owner-facing view) ──────────────────────────────────────

    @Transactional(readOnly = true)
    public OrgPublicDto getOrgPublicView(int orgId) {
        Organization org = organizationRepo.findById(orgId)
            .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        return OrgPublicDto.from(org);
    }

    @Transactional(readOnly = true)
    public List<OrgPublicDto> searchOrgsByName(String name) {
        return organizationRepo.findByNameContainingIgnoreCase(name)
            .stream().map(OrgPublicDto::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrgPublicDto> searchOrgsByService(String serviceName) {
        return organizationRepo.findByServiceName(serviceName)
            .stream().map(OrgPublicDto::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<com.example.OwnerService.models.Service> getOrgServices(int orgId) {
        if (!organizationRepo.existsById(orgId))
            throw new NoSuchElementException("Organization not found");
        return serviceRepo.findByOrganizationId(orgId);
    }

    @Transactional(readOnly = true)
    public Double getOrgMeanRating(int orgId) {
        List<Review> reviews = reviewRepo.findByOrganizationId(orgId);
        if (reviews.isEmpty()) return null;
        double mean = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        return Math.round(mean * 10.0) / 10.0;
    }

    // ── Reviews ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Review> getReviewsByOrg(int orgId) {
        if (!organizationRepo.existsById(orgId))
            throw new NoSuchElementException("Organization not found");
        return reviewRepo.findByOrganizationId(orgId);
    }

    @Transactional
    public Review submitReview(int ownerId, int orgId, Review review) {
        Owner owner = getById(ownerId);
        Organization org = organizationRepo.findById(orgId)
            .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        review.setOwner(owner);
        review.setOrganization(org);
        return reviewRepo.save(review);
    }

    @Transactional
    public void deleteReview(int ownerId, int reviewId) {
        Review review = reviewRepo.findByIdAndOwnerId(reviewId, ownerId)
            .orElseThrow(() -> new SecurityException("Review not found or does not belong to you"));
        reviewRepo.delete(review);
    }

    // ── Event Invitations ─────────────────────────────────────────────────────

    // Sender must be attending or have created the event.
    // Recipient must be a friend of the sender.
    // Duplicate invitations to the same event are blocked at the DB level and here.
    @Transactional
    public EventInvitation sendInvitation(int senderId, int eventId, int recipientId) {
        if (senderId == recipientId)
            throw new IllegalArgumentException("Cannot invite yourself");

        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));

        boolean isAttendee = event.getOwnerAttendees().stream().anyMatch(o -> o.getId() == senderId);
        boolean isCreator  = event.getOwnerCreator() != null && event.getOwnerCreator().getId() == senderId;
        if (!isAttendee && !isCreator)
            throw new SecurityException("You must be attending or have created this event to invite others");

        if (!ownerRepo.areFriends(senderId, recipientId))
            throw new IllegalArgumentException("You can only invite friends");

        if (invitationRepo.existsByEventIdAndRecipientId(eventId, recipientId))
            throw new IllegalStateException("This person has already been invited");

        boolean alreadyAttending = event.getOwnerAttendees().stream().anyMatch(o -> o.getId() == recipientId);
        if (alreadyAttending)
            throw new IllegalStateException("This person is already attending the event");

        Owner sender    = getById(senderId);
        Owner recipient = getById(recipientId);
        EventInvitation invitation = new EventInvitation();
        invitation.setEvent(event);
        invitation.setSender(sender);
        invitation.setRecipient(recipient);
        return invitationRepo.save(invitation);
    }

    public List<EventInvitation> getInvitations(int ownerId) {
        return invitationRepo.findByRecipientId(ownerId);
    }

    // Adds the owner as an attendee and deletes the invitation.
    @Transactional
    public void acceptInvitation(int invitationId, int ownerId) {
        EventInvitation invitation = invitationRepo.findById(invitationId)
            .orElseThrow(() -> new NoSuchElementException("Invitation not found"));
        if (invitation.getRecipient().getId() != ownerId)
            throw new SecurityException("Not your invitation");
        attendEvent(ownerId, invitation.getEvent().getId());
        invitationRepo.delete(invitation);
    }

    // Deletes the invitation with no further action.
    @Transactional
    public void declineInvitation(int invitationId, int ownerId) {
        EventInvitation invitation = invitationRepo.findById(invitationId)
            .orElseThrow(() -> new NoSuchElementException("Invitation not found"));
        if (invitation.getRecipient().getId() != ownerId)
            throw new SecurityException("Not your invitation");
        invitationRepo.delete(invitation);
    }

    // All pending invitations sent by this owner for a specific event (host view).
    @Transactional(readOnly = true)
    public List<EventInvitation> getEventInvitations(int senderId, int eventId) {
        return invitationRepo.findByEventIdAndSenderId(eventId, senderId);
    }

    // Host cancels an invitation they sent.
    @Transactional
    public void cancelEventInvitation(int senderId, int invitationId) {
        EventInvitation invitation = invitationRepo.findById(invitationId)
            .orElseThrow(() -> new NoSuchElementException("Invitation not found"));
        if (invitation.getSender().getId() != senderId)
            throw new SecurityException("Not your invitation");
        invitationRepo.delete(invitation);
    }

    // Host removes an owner attendee from their event.
    @Transactional
    public void removeOwnerAttendeeFromEvent(int creatorId, int eventId, int attendeeId) {
        Event event = eventRepo.findById(eventId)
            .orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (event.getOwnerCreator() == null || event.getOwnerCreator().getId() != creatorId)
            throw new SecurityException("Only the creator can remove attendees");
        event.getOwnerAttendees().removeIf(o -> o.getId() == attendeeId);
        eventRepo.save(event);
    }

    // ── Nearby ────────────────────────────────────────────────────────────────

    // Returns distinct orgs that have at least one location within :miles of (:lat, :lng).
    @Transactional(readOnly = true)
    public List<OrgPublicDto> getNearbyOrganizations(double lat, double lng, double miles) {
        List<Location> nearby = locationRepo.findWithinMiles(lat, lng, miles);
        Map<Integer, Organization> seen = new LinkedHashMap<>();
        for (Location loc : nearby) {
            Organization org = loc.getOrganization();
            if (org != null) seen.putIfAbsent(org.getId(), org);
        }
        return seen.values().stream()
            .map(OrgPublicDto::from)
            .collect(Collectors.toList());
    }

    // Returns onsite events whose room's location is within :miles.
    @Transactional(readOnly = true)
    public List<EventPublicDto> getNearbyEvents(double lat, double lng, double miles) {
        List<Event> events = eventRepo.findWithinMiles(lat, lng, miles);
        events.forEach(e -> {
            e.getUserAttendees().size();
            e.getOwnerAttendees().size();
            e.getDogs().size();
        });
        return events.stream().map(EventPublicDto::from).collect(Collectors.toList());
    }

    // ── Registration Requests ─────────────────────────────────────────────────

    @Transactional
    public RegistrationRequest sendRegistrationRequest(int ownerId, int dogId, int orgId) {
        Dog dog = verifyDogOwnership(ownerId, dogId);
        if (registrationRequestRepo.existsByDogIdAndOrganizationId(dogId, orgId))
            throw new IllegalStateException("Registration request already exists for this dog and organization");
        Organization org = organizationRepo.findById(orgId)
            .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        Owner owner = getById(ownerId);
        RegistrationRequest req = new RegistrationRequest();
        req.setOwner(owner);
        req.setDog(dog);
        req.setOrganization(org);
        return registrationRequestRepo.save(req);
    }

    public List<RegistrationRequest> getSentRegistrationRequests(int ownerId) {
        return registrationRequestRepo.findByOwnerId(ownerId);
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
