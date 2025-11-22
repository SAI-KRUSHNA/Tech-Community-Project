package com.community.controller;

import com.community.model.*;
import com.community.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/seed")
public class SeedDataController {
    
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final LikeRepository likeRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedDataController(UserRepository userRepository, CommunityRepository communityRepository,
                              PostRepository postRepository, FollowRepository followRepository,
                              LikeRepository likeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.postRepository = postRepository;
        this.followRepository = followRepository;
        this.likeRepository = likeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/load")
    public ResponseEntity<?> seedDatabase() {
        // Clear existing data
        likeRepository.deleteAll();
        followRepository.deleteAll();
        postRepository.deleteAll();
        communityRepository.deleteAll();
        userRepository.deleteAll();

        // Create Users
        User alice = createUser("alice", "alice@tech.com", "password", User.Role.CREATOR, "Full-stack developer passionate about React and Spring Boot");
        User bob = createUser("bob", "bob@tech.com", "password", User.Role.CREATOR, "DevOps engineer and cloud architecture enthusiast");
        User charlie = createUser("charlie", "charlie@tech.com", "password", User.Role.USER, "Learning web development and loving it!");
        User diana = createUser("diana", "diana@tech.com", "password", User.Role.CREATOR, "JavaScript developer | Open source contributor");
        User eve = createUser("eve", "eve@tech.com", "password", User.Role.USER, "Tech blogger and UI/UX designer");

        // Create Communities
        Community reactCommunity = createCommunity("React Developers", "A community for React.js enthusiasts", alice);
        Community javaCommunity = createCommunity("Java & Spring", "Everything about Java and Spring Framework", bob);
        Community devOpsCommunity = createCommunity("DevOps Hub", "Cloud, CI/CD, and infrastructure discussions", bob);
        Community webDevCommunity = createCommunity("Web Development", "General web development community", diana);
        Community techNews = createCommunity("Tech News", "Latest tech news and trends", null);

        // Create Posts
        createPost(alice, reactCommunity, "Just released a new React hooks tutorial! Check it out and let me know what you think. #React #WebDev", "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800", 15L);
        createPost(alice, null, "Working on a new project using React 18 and Suspense. The performance improvements are incredible!", null, 23L);
        
        createPost(bob, javaCommunity, "Spring Boot 3.2 is out! Here are the top 5 features you should know about...", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800", 31L);
        createPost(bob, devOpsCommunity, "Migrated our entire infrastructure to Kubernetes. Lessons learned and best practices.", null, 18L);
        createPost(bob, null, "Docker containers are game-changers for development environments. Who else agrees?", null, 42L);
        
        createPost(charlie, webDevCommunity, "Just finished my first full-stack project! Thanks to this amazing community for all the help!", "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800", 28L);
        
        createPost(diana, reactCommunity, "Building accessible React components: A comprehensive guide. Thread 🧵", null, 35L);
        createPost(diana, webDevCommunity, "CSS Grid vs Flexbox: When to use which? Here's my take after 5 years of web development", null, 19L);
        createPost(diana, null, "Open source contribution tip: Start with documentation! It's a great way to understand the codebase.", null, 12L);
        
        createPost(eve, techNews, "AI coding assistants are revolutionizing how we write code. What's your experience?", null, 27L);
        createPost(eve, webDevCommunity, "Just redesigned my portfolio. Feedback welcome!", "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=800", 16L);
        
        // Additional posts for feed
        createPost(alice, reactCommunity, "Pro tip: Use React.memo() wisely. Don't optimize prematurely!", null, 8L);
        createPost(bob, javaCommunity, "Understanding Spring Security filters and how they work together", null, 14L);
        createPost(diana, null, "Coffee + Code = Perfect Sunday morning ☕💻", null, 45L);
        createPost(charlie, null, "Finally understood closures in JavaScript! 🎉", null, 11L);
        createPost(eve, techNews, "The future of web development: What to learn in 2025", null, 33L);

        // Create Follows
        createFollow(charlie, alice, null);  // Charlie follows Alice
        createFollow(charlie, bob, null);    // Charlie follows Bob
        createFollow(charlie, diana, null);  // Charlie follows Diana
        createFollow(eve, alice, null);      // Eve follows Alice
        createFollow(eve, diana, null);      // Eve follows Diana
        createFollow(alice, bob, null);      // Alice follows Bob
        
        createFollow(charlie, null, reactCommunity);    // Charlie follows React community
        createFollow(charlie, null, webDevCommunity);   // Charlie follows Web Dev community
        createFollow(eve, null, reactCommunity);        // Eve follows React community
        createFollow(eve, null, techNews);              // Eve follows Tech News
        createFollow(alice, null, javaCommunity);       // Alice follows Java community

        return ResponseEntity.ok(Map.of(
            "message", "Database seeded successfully!",
            "users", 5,
            "communities", 5,
            "posts", 16,
            "follows", 11
        ));
    }

    private User createUser(String username, String email, String password, User.Role role, String bio) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setBio(bio);
        return userRepository.save(user);
    }

    private Community createCommunity(String name, String description, User owner) {
        Community community = new Community();
        community.setName(name);
        community.setDescription(description);
        community.setOwner(owner);
        return communityRepository.save(community);
    }

    private Post createPost(User author, Community community, String content, String imageUrl, Long likeCount) {
        Post post = new Post();
        post.setAuthor(author);
        post.setCommunity(community);
        post.setContent(content);
        post.setImageUrl(imageUrl);
        post.setLikeCount(likeCount);
        post.setCreatedAt(Instant.now().minusSeconds((long) (Math.random() * 604800))); // Random time in last week
        return postRepository.save(post);
    }

    private Follow createFollow(User follower, User followedCreator, Community followedCommunity) {
        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowedCreator(followedCreator);
        follow.setFollowedCommunity(followedCommunity);
        return followRepository.save(follow);
    }
}
