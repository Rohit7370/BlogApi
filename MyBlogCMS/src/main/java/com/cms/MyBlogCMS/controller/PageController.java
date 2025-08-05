package com.cms.MyBlogCMS.controller;

import org.springframework.web.bind.annotation.RestController;

import com.cms.MyBlogCMS.dto.PageRequest;
import com.cms.MyBlogCMS.dto.PageResponse;
import com.cms.MyBlogCMS.service.PageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pages")
public class PageController {

    @Autowired private PageService pageService;

    @GetMapping
    public List<PageResponse> getPublishedPages() {
        return pageService.getAllPublishedPages();
    }

    @PostMapping
    public PageResponse create(@RequestBody PageRequest req) {
        return pageService.create(req);
    }

    @PutMapping("/{id}")
    public PageResponse update(@PathVariable Long id, @RequestBody PageRequest req) {
        return pageService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        pageService.delete(id);
        return "Page deleted";
    }
}

