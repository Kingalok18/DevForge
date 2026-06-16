package com.techie.microservices.user.controller;

import com.techie.microservices.user.dto.UserProfileRequest;
import com.techie.microservices.user.dto.UserProfileResponse;
import com.techie.microservices.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse getProfile(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Name", required = false) String headerUsername,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestParam(value = "username", required = false) String paramUsername,
            @RequestParam(value = "email", required = false) String paramEmail) {
        
        // Use headers if present, else fallback to query params (for testing/local development)
        String userId = headerUserId != null ? headerUserId : paramUserId;
        String username = headerUsername != null ? headerUsername : paramUsername;
        String email = headerEmail != null ? headerEmail : paramEmail;

        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Fetching profile for user: {}", userId);
        return userService.getOrCreateProfile(userId, username, email);
    }

    @PutMapping("/profile")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse updateProfile(
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String paramUserId,
            @RequestBody UserProfileRequest request) {
        
        String userId = headerUserId != null ? headerUserId : paramUserId;
        if (userId == null) {
            throw new IllegalArgumentException("User identifier 'X-User-Id' header or 'userId' query parameter must be provided.");
        }

        log.info("Updating profile for user: {}", userId);
        return userService.updateProfile(userId, request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse getProfileById(@PathVariable("id") String id) {
        log.info("Fetching public profile for user id: {}", id);
        return userService.getProfileById(id);
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public List<UserProfileResponse> searchBySkill(@RequestParam("skill") String skill) {
        log.info("Searching user profiles for skill: {}", skill);
        return userService.searchBySkill(skill);
    }

    @PostMapping("/{id}/reputation")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse awardReputation(
            @PathVariable("id") String id,
            @RequestParam("points") int points) {
        log.info("Awarding {} reputation points to user: {}", points, id);
        return userService.awardReputationPoints(id, points);
    }
}
