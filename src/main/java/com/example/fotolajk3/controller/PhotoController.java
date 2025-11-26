package com.example.fotolajk3.controller;

import com.example.fotolajk3.dto.CreatePhotoRequest;
import com.example.fotolajk3.dto.PhotoDto;
import com.example.fotolajk3.dto.UpdatePhotoRequest;
import com.example.fotolajk3.service.PhotoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/photos")
@CrossOrigin
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    // GOST + USER + ADMIN
    @GetMapping
    public List<PhotoDto> getAllPhotos() {
        return photoService.getAllPhotos();
    }

    @GetMapping("/{id}")
    public PhotoDto getPhoto(@PathVariable Long id) {
        return photoService.getPhotoById(id);
    }

    @GetMapping("/user/{username}")
    public List<PhotoDto> getPhotosByUser(@PathVariable String username) {
        return photoService.getPhotosByUser(username);
    }

    // USER + ADMIN (zahvaljujući SecurityConfig)
    @PostMapping
    public ResponseEntity<PhotoDto> createPhoto(@Valid @RequestBody CreatePhotoRequest request,
                                                Principal principal) {
        PhotoDto created = photoService.createPhoto(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public PhotoDto updatePhoto(@PathVariable Long id,
                                @RequestBody UpdatePhotoRequest request,
                                Principal principal) {
        return photoService.updatePhoto(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePhoto(@PathVariable Long id,
                                            Principal principal) {
        photoService.deletePhoto(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
