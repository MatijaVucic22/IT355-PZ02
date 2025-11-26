package com.example.fotolajk3.service;

import com.example.fotolajk3.dto.CreatePhotoRequest;
import com.example.fotolajk3.dto.PhotoDto;
import com.example.fotolajk3.dto.UpdatePhotoRequest;
import com.example.fotolajk3.model.Photo;
import com.example.fotolajk3.model.Role;
import com.example.fotolajk3.model.User;
import com.example.fotolajk3.repository.PhotoRepository;
import com.example.fotolajk3.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;

    public PhotoService(PhotoRepository photoRepository,
                        UserRepository userRepository) {
        this.photoRepository = photoRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PhotoDto createPhoto(CreatePhotoRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Photo photo = new Photo();
        photo.setTitle(request.getTitle());
        photo.setDescription(request.getDescription());
        photo.setImageUrl(request.getImageUrl());
        photo.setUser(user);

        Photo saved = photoRepository.save(photo);
        return mapToDto(saved);
    }

    @Transactional
    public PhotoDto updatePhoto(Long photoId, UpdatePhotoRequest request, String username) {
        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new RuntimeException("Photo not found"));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // vlasnik ili admin
        if (!photo.getUser().getId().equals(currentUser.getId())
                && currentUser.getRole() != Role.ROLE_ADMIN) {
            throw new RuntimeException("You are not allowed to edit this photo");
        }

        if (request.getTitle() != null) {
            photo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            photo.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null) {
            photo.setImageUrl(request.getImageUrl());
        }

        return mapToDto(photo);
    }

    @Transactional
    public void deletePhoto(Long id, String username) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Photo not found"));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isOwner = photo.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Nemate dozvolu da obrišete ovu fotografiju.");
        }

        photoRepository.delete(photo);
    }

    public List<PhotoDto> getAllPhotos() {
        return photoRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PhotoDto getPhotoById(Long id) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Photo not found"));
        return mapToDto(photo);
    }

    public List<PhotoDto> getPhotosByUser(String username) {
        return photoRepository.findByUserUsername(username).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PhotoDto mapToDto(Photo photo) {
        return new PhotoDto(
                photo.getId(),
                photo.getTitle(),
                photo.getDescription(),
                photo.getImageUrl(),
                photo.getUser() != null ? photo.getUser().getUsername() : null,
                photo.getCreatedAt()
        );
    }
}
