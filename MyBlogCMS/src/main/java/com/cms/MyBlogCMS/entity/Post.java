package com.cms.MyBlogCMS.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Post {
    @Id
    @GeneratedValue
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content; // HTML or Markdown

    private String status; // Draft, Published, Scheduled

    private LocalDateTime scheduledAt;

    @ManyToOne
    private User author;

    @ManyToOne
    private Category category;

    @ManyToMany
    private Set<Tag> tags = new HashSet<>();

    private String coverImagePath;
}

