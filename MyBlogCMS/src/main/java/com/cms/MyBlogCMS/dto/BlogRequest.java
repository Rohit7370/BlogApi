package com.cms.MyBlogCMS.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class BlogRequest {
    private String title;
    private String content;
    private boolean published;
}

