package com.cms.MyBlogCMS.service;

import com.cms.MyBlogCMS.dto.*;
import com.cms.MyBlogCMS.entity.Page;
import com.cms.MyBlogCMS.entity.Role;
import com.cms.MyBlogCMS.entity.User;
import com.cms.MyBlogCMS.repository.PageRepository;
import com.cms.MyBlogCMS.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PageService {

    @Autowired private PageRepository pageRepo;
    @Autowired private UserRepository userRepo;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email).orElseThrow();
    }

    public PageResponse mapToResponse(Page page) {
        return PageResponse.builder()
                .id(page.getId())
                .title(page.getTitle())
                .content(page.getContent())
                .slug(page.getSlug())
                .published(page.isPublished())
                .publishedAt(page.getPublishedAt())
                .build();
    }

    public List<PageResponse> getAllPublishedPages() {
        return pageRepo.findByPublishedTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PageResponse create(PageRequest req) {
        User user = getCurrentUser();
        if (!user.getRoles().contains(Role.ADMIN) && !user.getRoles().contains(Role.EDITOR)) {
            throw new RuntimeException("Access denied");
        }

        Page page = Page.builder()
                .title(req.getTitle())
                .content(req.getContent())
                .slug(generateSlug(req.getTitle()))
                .published(req.isPublished())
                .publishedAt(req.isPublished() ? LocalDateTime.now() : null)
                .build();

        return mapToResponse(pageRepo.save(page));
    }

    @Transactional
    public PageResponse update(Long id, PageRequest req) {
        User user = getCurrentUser();
        if (!user.getRoles().contains(Role.ADMIN) && !user.getRoles().contains(Role.EDITOR)) {
            throw new RuntimeException("Access denied");
        }

        Page page = pageRepo.findById(id).orElseThrow();
        page.setTitle(req.getTitle());
        page.setContent(req.getContent());
        page.setPublished(req.isPublished());
        page.setPublishedAt(req.isPublished() ? LocalDateTime.now() : null);
        return mapToResponse(pageRepo.save(page));
    }

    @Transactional
    public void delete(Long id) {
        User user = getCurrentUser();
        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new RuntimeException("Only admin can delete");
        }

        pageRepo.deleteById(id);
    }

    private String generateSlug(String title) {
        return title.toLowerCase().replaceAll("[^a-z0-9]+", "-");
    }
}

