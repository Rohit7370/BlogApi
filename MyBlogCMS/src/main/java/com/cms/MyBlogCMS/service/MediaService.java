package com.cms.MyBlogCMS.service;

import com.cms.MyBlogCMS.entity.*;
import com.cms.MyBlogCMS.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cms.MyBlogCMS.dto.MediaResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;


import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class MediaService {

    @Value("${media.upload.dir}")
    private String uploadDir;

    @Value("${media.base.url}")
    private String mediaBaseUrl;

    @Autowired private MediaRepository mediaRepo;
    @Autowired private UserRepository userRepo;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    private User getCurrentUser() {
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepo.findByEmail(email).orElseThrow();
    }

    public Media uploadFile(MultipartFile file) throws IOException {
        User user = getCurrentUser();

        String original = file.getOriginalFilename();
        String ext = original.substring(original.lastIndexOf("."));
        String uniqueName = UUID.randomUUID().toString() + ext;

        Path filePath = Paths.get(uploadDir).resolve(uniqueName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String fileUrl = mediaBaseUrl + uniqueName;

        Media media = Media.builder()
                .originalFileName(original)
                .storedFileName(uniqueName)
                .contentType(file.getContentType())
                .uploadedAt(LocalDateTime.now())
                .url(fileUrl)
                .uploadedBy(user)
                .build();

        return mediaRepo.save(media);
    }


    public MediaResponse mapToDto(Media media) {
        return MediaResponse.builder()
                .id(media.getId())
                .originalFileName(media.getOriginalFileName())
                .url(media.getUrl())
                .contentType(media.getContentType())
                .uploadedAt(media.getUploadedAt())
                .uploadedBy(media.getUploadedBy().getEmail())
                .build();
    }


    public List<MediaResponse> listAllMedia() {
        User user = getCurrentUser();
        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new RuntimeException("Only admin can list all media");
        }

        return mediaRepo.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }


    public void deleteMedia(Long id) {
        User user = getCurrentUser();
        if (!user.getRoles().contains(Role.ADMIN)) {
            throw new RuntimeException("Only admin can delete media");
        }

        Media media = mediaRepo.findById(id).orElseThrow();
        Path path = Paths.get(uploadDir).resolve(media.getStoredFileName());

        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file", e);
        }

        mediaRepo.delete(media);
    }

    public MediaResponse uploadMediaFile(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        long maxFileSize = 5 * 1024 * 1024; // 5 MB

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("File too large (max 5MB)");
        }

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files allowed");
        }

        Media saved = this.uploadFileRaw(file);
        return mapToDto(saved);
    }


    private Media uploadFileRaw(MultipartFile file) throws IOException {
        User user = getCurrentUser();
        String original = file.getOriginalFilename();
        String ext = original.substring(original.lastIndexOf("."));
        String uniqueName = UUID.randomUUID().toString() + ext;

        Path filePath = Paths.get(uploadDir).resolve(uniqueName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String fileUrl = mediaBaseUrl + uniqueName;

        return mediaRepo.save(Media.builder()
                .originalFileName(original)
                .storedFileName(uniqueName)
                .contentType(file.getContentType())
                .uploadedAt(LocalDateTime.now())
                .url(fileUrl)
                .uploadedBy(user)
                .build());
    }

}

