package com.community.repository;

import com.community.model.Post;
import com.community.model.User;
import com.community.model.Community;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthor(User author);
    List<Post> findByCommunity(Community community);
}
