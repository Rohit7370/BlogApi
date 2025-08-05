package com.cms.MyBlogCMS.service;

import com.cms.MyBlogCMS.dto.*;
import com.cms.MyBlogCMS.entity.*;
import com.cms.MyBlogCMS.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BlogService {

    @Autowired private BlogRepository blogRepo;
    @Autowired private UserRepository userRepo;

    public BlogResponse mapToResponse(Blog blog) {
        return BlogResponse.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .content(blog.getContent())
                .slug(blog.getSlug())
                .published(blog.isPublished())
                .publishedAt(blog.getPublishedAt())
                .authorEmail(blog.getAuthor().getEmail())
                .build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email).orElseThrow();
    }

    @Transactional
    public BlogResponse createBlog(BlogRequest req) {
        User user = getCurrentUser();

        if (!user.getRoles().contains(Role.ADMIN) &&
                !user.getRoles().contains(Role.EDITOR) &&
                !user.getRoles().contains(Role.AUTHOR)) {
            throw new RuntimeException("Access denied");
        }

        Blog blog = Blog.builder()
                .title(req.getTitle())
                .content(req.getContent())
                .slug(generateSlug(req.getTitle()))
                .published(req.isPublished())
                .publishedAt(req.isPublished() ? LocalDateTime.now() : null)
                .author(user)
                .build();

        return mapToResponse(blogRepo.save(blog));
    }

    public List<BlogResponse> getAllBlogs() {
        return blogRepo.findByPublishedTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<BlogResponse> getMyBlogs() {
        User user = getCurrentUser();
        return blogRepo.findByAuthor(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BlogResponse updateBlog(Long id, BlogRequest req) {
        User user = getCurrentUser();
        Blog blog = blogRepo.findById(id).orElseThrow();

        boolean isOwner = blog.getAuthor().getId().equals(user.getId());
        boolean isEditorOrAdmin = user.getRoles().contains(Role.EDITOR) || user.getRoles().contains(Role.ADMIN);

        if (!isOwner && !isEditorOrAdmin) {
            throw new RuntimeException("You cannot update this blog");
        }

        blog.setTitle(req.getTitle());
        blog.setContent(req.getContent());
        blog.setPublished(req.isPublished());
        blog.setPublishedAt(req.isPublished() ? LocalDateTime.now() : null);

        return mapToResponse(blogRepo.save(blog));
    }

    @Transactional
    public void deleteBlog(Long id) {
        User user = getCurrentUser();
        Blog blog = blogRepo.findById(id).orElseThrow();

        if (!user.getRoles().contains(Role.ADMIN) &&
                !user.getRoles().contains(Role.EDITOR)) {
            throw new RuntimeException("Only admin/editor can delete");
        }

        blogRepo.delete(blog);
    }

    private String generateSlug(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }
}

