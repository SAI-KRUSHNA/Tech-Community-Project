package com.community.controller;

import com.community.model.Community;
import com.community.model.Like;
import com.community.model.Post;
import com.community.model.User;
import com.community.repository.CommunityRepository;
import com.community.repository.LikeRepository;
import com.community.repository.PostRepository;
import com.community.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final LikeRepository likeRepository;

    public PostController(PostRepository postRepository, UserRepository userRepository,
                          CommunityRepository communityRepository, LikeRepository likeRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.likeRepository = likeRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreatePostRequest req, Authentication auth) {
        User author = userRepository.findByUsername(auth.getName()).orElse(null);
        if (author == null) return ResponseEntity.status(401).build();
        Post p = new Post();
        p.setAuthor(author);
        if (req.communityId() != null) {
            Community c = communityRepository.findById(req.communityId()).orElse(null);
            p.setCommunity(c);
        }
        p.setContent(req.content());
        p.setImageUrl(req.imageUrl());
        postRepository.save(p);
        return ResponseEntity.ok(p);
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<?> like(@PathVariable Long postId, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        Post post = postRepository.findById(postId).orElse(null);
        if (user == null || post == null) return ResponseEntity.badRequest().build();
        if (likeRepository.findByUserAndPost(user, post).isPresent()) {
            return ResponseEntity.ok(Map.of("status", "already_liked"));
        }
        Like like = new Like();
        like.setUser(user);
        like.setPost(post);
        likeRepository.save(like);
        post.setLikeCount(likeRepository.countByPost(post));
        postRepository.save(post);
        return ResponseEntity.ok(Map.of("status", "liked", "likeCount", post.getLikeCount()));
    }

    @DeleteMapping("/{postId}/like")
    public ResponseEntity<?> unlike(@PathVariable Long postId, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        Post post = postRepository.findById(postId).orElse(null);
        if (user == null || post == null) return ResponseEntity.badRequest().build();
        var likeOpt = likeRepository.findByUserAndPost(user, post);
        if (likeOpt.isEmpty()) return ResponseEntity.ok(Map.of("status", "not_liked"));
        likeRepository.delete(likeOpt.get());
        post.setLikeCount(likeRepository.countByPost(post));
        postRepository.save(post);
        return ResponseEntity.ok(Map.of("status", "unliked", "likeCount", post.getLikeCount()));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<?> getUserPosts(@PathVariable String username, Authentication auth) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        
        User currentUser = userRepository.findByUsername(auth.getName()).orElse(null);
        
        List<Post> posts = postRepository.findAll().stream()
                .filter(p -> p.getAuthor() != null && p.getAuthor().getId().equals(user.getId()))
                .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                .collect(Collectors.toList());
        
        // Add likedByCurrentUser flag to each post
        List<Map<String, Object>> postsWithLikeStatus = posts.stream().map(post -> {
            boolean likedByCurrentUser = currentUser != null && 
                likeRepository.findByUserAndPost(currentUser, post).isPresent();
            return createPostDto(post, likedByCurrentUser);
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(postsWithLikeStatus);
    }

    @GetMapping("/community/{communityId}")
    public ResponseEntity<?> getCommunityPosts(@PathVariable Long communityId, Authentication auth) {
        Community community = communityRepository.findById(communityId).orElse(null);
        if (community == null) return ResponseEntity.notFound().build();
        
        User currentUser = userRepository.findByUsername(auth.getName()).orElse(null);
        
        List<Post> posts = postRepository.findAll().stream()
                .filter(p -> p.getCommunity() != null && p.getCommunity().getId().equals(communityId))
                .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                .collect(Collectors.toList());
        
        // Add likedByCurrentUser flag to each post
        List<Map<String, Object>> postsWithLikeStatus = posts.stream().map(post -> {
            boolean likedByCurrentUser = currentUser != null && 
                likeRepository.findByUserAndPost(currentUser, post).isPresent();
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

    public record CreatePostRequest(String content, String imageUrl, Long communityId) {}
}
