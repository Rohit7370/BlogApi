package com.cms.MyBlogCMS.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BlogResponse {
    private Long id;
    private String title;
    private String content;
    private String slug;
    private boolean published;
    private String authorEmail;
    private LocalDateTime publishedAt;
}

