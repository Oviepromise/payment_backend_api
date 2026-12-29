package com.payment_api.payment_backend_api.controllers;

import com.payment_api.payment_backend_api.dtos.ProfileImageResponse;
import com.payment_api.payment_backend_api.entities.User;
import com.payment_api.payment_backend_api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
public class UserProfileController {

private static final String UPLOAD_DIR = "uploads/profiles/";

@Autowired
private UserRepository userRepository;

@PostMapping("/upload-image")
public ResponseEntity<?> uploadProfileImage(@RequestParam("image") MultipartFile file,
                                            Authentication authentication) throws IOException {
    
    if (file.isEmpty()) {
        return ResponseEntity.badRequest().body("File is empty");
    }
    
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
        return ResponseEntity.badRequest().body("Only image files are allowed");
    }
    
    String extension = contentType.split("/")[1];
    String fileName = UUID.randomUUID() + "." + extension;
    
    Path uploadPath = Paths.get(UPLOAD_DIR);
    Files.createDirectories(uploadPath);
    
    Path filePath = uploadPath.resolve(fileName);
    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
    
    String email = authentication.getName();
    User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));
    
    user.setProfileImageUrl("/uploads/profiles/" + fileName);
    userRepository.save(user);
    
    return ResponseEntity.ok(ProfileImageResponse.builder()
                                     .profileImageUrl(user.getProfileImageUrl())
                                     .message("Profile image uploaded successfully")
                                     .build());
}
}