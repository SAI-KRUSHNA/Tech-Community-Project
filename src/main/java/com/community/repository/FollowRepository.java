package com.community.repository;

import com.community.model.Follow;
import com.community.model.User;
import com.community.model.Community;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {
    List<Follow> findByFollower(User follower);
    Optional<Follow> findByFollowerAndFollowedCreator(User follower, User followedCreator);
    Optional<Follow> findByFollowerAndFollowedCommunity(User follower, Community followedCommunity);
}
