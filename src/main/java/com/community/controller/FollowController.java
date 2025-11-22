package com.community.controller;

import com.community.model.Community;
import com.community.model.Follow;
import com.community.model.User;
import com.community.repository.CommunityRepository;
import com.community.repository.FollowRepository;
import com.community.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follows")
public class FollowController {
    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;

    public FollowController(FollowRepository followRepository, UserRepository userRepository, CommunityRepository communityRepository) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
    }

    @GetMapping
    public List<Follow> myFollows(Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        return followRepository.findByFollower(me);
    }

    @PostMapping("/creators/{creatorId}")
    public ResponseEntity<?> followCreator(@PathVariable Long creatorId, Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        User creator = userRepository.findById(creatorId).orElse(null);
        if (me == null || creator == null) return ResponseEntity.badRequest().build();
        if (followRepository.findByFollowerAndFollowedCreator(me, creator).isPresent()) {
            return ResponseEntity.ok(Map.of("status", "already_following"));
        }
        Follow f = new Follow();
        f.setFollower(me);
        f.setFollowedCreator(creator);
        followRepository.save(f);
        return ResponseEntity.ok(Map.of("status", "following_creator"));
    }

    @DeleteMapping("/creators/{creatorId}")
    public ResponseEntity<?> unfollowCreator(@PathVariable Long creatorId, Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        User creator = userRepository.findById(creatorId).orElse(null);
        if (me == null || creator == null) return ResponseEntity.badRequest().build();
        var f = followRepository.findByFollowerAndFollowedCreator(me, creator);
        if (f.isEmpty()) return ResponseEntity.ok(Map.of("status", "not_following"));
        followRepository.delete(f.get());
        return ResponseEntity.ok(Map.of("status", "unfollowed_creator"));
    }

    @PostMapping("/communities/{communityId}")
    public ResponseEntity<?> followCommunity(@PathVariable Long communityId, Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        Community community = communityRepository.findById(communityId).orElse(null);
        if (me == null || community == null) return ResponseEntity.badRequest().build();
        if (followRepository.findByFollowerAndFollowedCommunity(me, community).isPresent()) {
            return ResponseEntity.ok(Map.of("status", "already_following"));
        }
        Follow f = new Follow();
        f.setFollower(me);
        f.setFollowedCommunity(community);
        followRepository.save(f);
        return ResponseEntity.ok(Map.of("status", "following_community"));
    }

    @DeleteMapping("/communities/{communityId}")
    public ResponseEntity<?> unfollowCommunity(@PathVariable Long communityId, Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        Community community = communityRepository.findById(communityId).orElse(null);
        if (me == null || community == null) return ResponseEntity.badRequest().build();
        var f = followRepository.findByFollowerAndFollowedCommunity(me, community);
        if (f.isEmpty()) return ResponseEntity.ok(Map.of("status", "not_following"));
        followRepository.delete(f.get());
        return ResponseEntity.ok(Map.of("status", "unfollowed_community"));
    }
}
