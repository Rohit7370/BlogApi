package com.cms.MyBlogCMS.repository;

import com.cms.MyBlogCMS.entity.Blog;
import com.cms.MyBlogCMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlogRepository extends JpaRepository<Blog, Long> {
    List<Blog> findByPublishedTrue();
    List<Blog> findByAuthor(User author);
}

