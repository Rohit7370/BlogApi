package com.cms.MyBlogCMS.service;

import com.cms.MyBlogCMS.dto.*;
import com.cms.MyBlogCMS.entity.User;
import com.cms.MyBlogCMS.repository.UserRepository;
import com.cms.MyBlogCMS.security.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtProvider jwtProvider;

    public void register(RegisterRequest request) {
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use.");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(request.getRoles())
                .build();

        userRepo.save(user);
    }

//    public AuthResponse login(AuthRequest request) {
//        Authentication auth = authManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.getEmail(), request.getPassword()
//                )
//        );
//
//        String token = jwtProvider.generateToken(request.getEmail());
//
//        return new AuthResponse(token, request.getEmail());
//    }


//this is added ie login method is modified to resolve 403. here i am fetchinh token from actual authenticated user not from request.getEmail()
    public AuthResponse login(AuthRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()
                )
        );

        // Get authenticated user details
        org.springframework.security.core.userdetails.User principal =
                (org.springframework.security.core.userdetails.User) auth.getPrincipal();

        // Generate token from actual authenticated username
        String token = jwtProvider.generateToken(principal.getUsername());

        System.out.println("Inside AythService login method()...!!");

        return new AuthResponse(token, principal.getUsername());
    }

}

