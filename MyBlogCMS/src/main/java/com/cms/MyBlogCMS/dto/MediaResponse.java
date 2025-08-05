package com.cms.MyBlogCMS.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MediaResponse {
    private Long id;
    private String originalFileName;
    private String url;
    private String contentType;
    private LocalDateTime uploadedAt;
    private String uploadedBy;
}

