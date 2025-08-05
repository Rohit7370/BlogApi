package com.cms.MyBlogCMS.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class PageRequest {
    private String title;
    private String content;
    private boolean published;
}

