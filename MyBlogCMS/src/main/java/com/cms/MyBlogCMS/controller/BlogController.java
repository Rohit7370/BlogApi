package com.cms.MyBlogCMS.controller;

import com.cms.MyBlogCMS.dto.*;
import com.cms.MyBlogCMS.service.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
public class BlogController {

    @Autowired private BlogService blogService;

    @PostMapping
    public BlogResponse create(@RequestBody BlogRequest request) {
        return blogService.createBlog(request);
    }

    @GetMapping("/my")
    public List<BlogResponse> getMyBlogs() {
        return blogService.getMyBlogs();
    }

    @GetMapping
    public List<BlogResponse> getPublishedBlogs() {
        return blogService.getAllBlogs();
    }

    @PutMapping("/{id}")
    public BlogResponse update(@PathVariable Long id, @RequestBody BlogRequest request) {
        return blogService.updateBlog(id, request);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return "Deleted";
    }

    @GetMapping("/test")
    public String secure() {
        return "Access granted!";
    }

}

