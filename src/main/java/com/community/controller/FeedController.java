package com.community.controller;

import com.community.model.Community;
import com.community.model.Follow;
import com.community.model.Post;
import com.community.model.User;
import com.community.repository.CommunityRepository;
import com.community.repository.FollowRepository;
import com.community.repository.PostRepository;
import com.community.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/feed")
public class FeedController {
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final PostRepository postRepository;

    public FeedController(UserRepository userRepository, FollowRepository followRepository, PostRepository postRepository) {
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.postRepository = postRepository;
    }

    @GetMapping
    public ResponseEntity<?> myFeed(Authentication auth) {
        User me = userRepository.findByUsername(auth.getName()).orElse(null);
        if (me == null) return ResponseEntity.status(401).build();
        List<Follow> follows = followRepository.findByFollower(me);
        Set<Long> creatorIds = follows.stream()
                .map(Follow::getFollowedCreator)
                .filter(Objects::nonNull)
                .map(User::getId)
                .collect(Collectors.toSet());
        Set<Long> communityIds = follows.stream()
                .map(Follow::getFollowedCommunity)
                .filter(Objects::nonNull)
                .map(Community::getId)
                .collect(Collectors.toSet());

        List<Post> posts = new ArrayList<>();
        if (!creatorIds.isEmpty()) {
            posts.addAll(postRepository.findAll().stream()
                    .filter(p -> p.getAuthor() != null && creatorIds.contains(p.getAuthor().getId()))
                    .collect(Collectors.toList()));
        }
        if (!communityIds.isEmpty()) {
            posts.addAll(postRepository.findAll().stream()
                    .filter(p -> p.getCommunity() != null && communityIds.contains(p.getCommunity().getId()))
                    .collect(Collectors.toList()));
        }
        posts.sort(Comparator.comparing(Post::getCreatedAt).reversed());
        return ResponseEntity.ok(posts);
    }
}
