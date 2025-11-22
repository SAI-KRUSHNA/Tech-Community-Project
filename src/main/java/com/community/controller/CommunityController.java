package com.community.controller;

import com.community.model.Community;
import com.community.model.User;
import com.community.repository.CommunityRepository;
import com.community.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/communities")
public class CommunityController {
    private final CommunityRepository communityRepository;
    private final UserRepository userRepository;

    public CommunityController(CommunityRepository communityRepository, UserRepository userRepository) {
        this.communityRepository = communityRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Community> list() {
        return communityRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateCommunityRequest req, Authentication auth) {
        if (communityRepository.findByName(req.name()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "name_taken"));
        }
        User owner = null;
        if (req.ownerIsCurrentUser()) {
            owner = userRepository.findByUsername(auth.getName()).orElse(null);
        }
        Community c = new Community();
        c.setName(req.name());
        c.setDescription(req.description());
        c.setOwner(owner);
        communityRepository.save(c);
        return ResponseEntity.ok(c);
    }

    public record CreateCommunityRequest(String name, String description, boolean ownerIsCurrentUser) {}
}
