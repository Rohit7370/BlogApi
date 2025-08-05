package com.cms.MyBlogCMS.dto;

import com.cms.MyBlogCMS.entity.Role;
import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Set<Role> roles;
}

