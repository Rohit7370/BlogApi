package com.cms.MyBlogCMS.controller;

import com.cms.MyBlogCMS.dto.MediaResponse;
import com.cms.MyBlogCMS.entity.Media;
import com.cms.MyBlogCMS.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    @Autowired private MediaService mediaService;

    @PostMapping("/upload")
    public Media upload(@RequestParam("file") MultipartFile file) throws Exception {
        return mediaService.uploadFile(file);
    }

    @PostMapping("/uploadMedia")
    public MediaResponse uploadMedia(@RequestParam("file") MultipartFile file) throws Exception {
        return mediaService.uploadMediaFile(file);
    }

    @GetMapping
    public List<MediaResponse> getAll() {
        return mediaService.listAllMedia();
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        mediaService.deleteMedia(id);
        return "Deleted successfully";
    }
}

