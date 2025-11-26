package com.example.fotolajk3.service;

import com.example.fotolajk3.dto.CommentDto;
import com.example.fotolajk3.dto.CreateCommentRequest;
import com.example.fotolajk3.model.Comment;
import com.example.fotolajk3.model.Photo;
import com.example.fotolajk3.model.Role;
import com.example.fotolajk3.model.User;
import com.example.fotolajk3.repository.CommentRepository;
import com.example.fotolajk3.repository.PhotoRepository;
import com.example.fotolajk3.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final PhotoRepository photoRepository;

    public CommentService(CommentRepository commentRepository,
                          UserRepository userRepository,
                          PhotoRepository photoRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.photoRepository = photoRepository;
    }

    @Transactional
    public CommentDto addComment(CreateCommentRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Photo photo = photoRepository.findById(request.getPhotoId())
                .orElseThrow(() -> new RuntimeException("Photo not found"));

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUser(user);
        comment.setPhoto(photo);

        Comment saved = commentRepository.save(comment);
        return mapToDto(saved);
    }

    public List<CommentDto> getCommentsForPhoto(Long photoId) {
        return commentRepository.findByPhotoId(photoId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteComment(Long id, String username) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isOwner = comment.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Nemate dozvolu da obrišete ovaj komentar.");
        }

        commentRepository.delete(comment);
    }

    private CommentDto mapToDto(Comment comment) {
        return new CommentDto(
                comment.getId(),
                comment.getContent(),
                comment.getUser() != null ? comment.getUser().getUsername() : null,
                comment.getPhoto() != null ? comment.getPhoto().getId() : null,
                comment.getCreatedAt()
        );
    }
}
