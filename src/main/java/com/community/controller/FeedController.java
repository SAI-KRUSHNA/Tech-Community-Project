package com.community.controller;

import com.community.model.Community;
import com.community.model.Follow;
import com.community.model.Post;
import com.community.model.User;
import com.community.repository.FollowRepository;
import com.community.repository.LikeRepository;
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
    private final LikeRepository likeRepository;

    public FeedController(UserRepository userRepository, FollowRepository followRepository, 
                         PostRepository postRepository, LikeRepository likeRepository) {
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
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
        
        // Add likedByCurrentUser flag to each post
        List<Map<String, Object>> postsWithLikeStatus = posts.stream().map(post -> {
            boolean likedByCurrentUser = likeRepository.findByUserAndPost(me, post).isPresent();
            return createPostDto(post, likedByCurrentUser);
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(postsWithLikeStatus);
    }
    
    private Map<String, Object> createPostDto(Post post, boolean likedByCurrentUser) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", post.getId());
        dto.put("content", post.getContent());
        dto.put("imageUrl", post.getImageUrl());
        dto.put("createdAt", post.getCreatedAt());
        dto.put("likeCount", post.getLikeCount());
        dto.put("likedByCurrentUser", likedByCurrentUser);
        
        if (post.getAuthor() != null) {
            Map<String, Object> authorDto = new HashMap<>();
            authorDto.put("id", post.getAuthor().getId());
            authorDto.put("username", post.getAuthor().getUsername());
            authorDto.put("role", post.getAuthor().getRole().name());
            authorDto.put("bio", post.getAuthor().getBio());
            dto.put("author", authorDto);
        }
        
        if (post.getCommunity() != null) {
            Map<String, Object> communityDto = new HashMap<>();
            communityDto.put("id", post.getCommunity().getId());
            communityDto.put("name", post.getCommunity().getName());
            dto.put("community", communityDto);
        }
        
        return dto;
    }
}
