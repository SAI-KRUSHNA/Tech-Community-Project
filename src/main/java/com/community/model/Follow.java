package com.community.model;

import jakarta.persistence.*;

@Entity
@Table(name = "follows")
public class Follow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "follower_id")
    private User follower;

    @ManyToOne
    @JoinColumn(name = "followed_creator_id")
    private User followedCreator; // one of followedCreator or followedCommunity is set

    @ManyToOne
    @JoinColumn(name = "followed_community_id")
    private Community followedCommunity;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFollower() { return follower; }
    public void setFollower(User follower) { this.follower = follower; }
    public User getFollowedCreator() { return followedCreator; }
    public void setFollowedCreator(User followedCreator) { this.followedCreator = followedCreator; }
    public Community getFollowedCommunity() { return followedCommunity; }
    public void setFollowedCommunity(Community followedCommunity) { this.followedCommunity = followedCommunity; }
}
