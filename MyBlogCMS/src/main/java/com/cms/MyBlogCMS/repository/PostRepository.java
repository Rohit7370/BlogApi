package com.cms.MyBlogCMS.repository;

import com.cms.MyBlogCMS.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByStatus(String status);
}
