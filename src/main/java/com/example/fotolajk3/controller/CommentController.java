package com.example.fotolajk3.controller;

import com.example.fotolajk3.dto.CommentDto;
import com.example.fotolajk3.dto.CreateCommentRequest;
import com.example.fotolajk3.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // GOST + USER + ADMIN: čitanje komentara za sliku
    @GetMapping("/photo/{photoId}")
    public List<CommentDto> getCommentsForPhoto(@PathVariable Long photoId) {
        return commentService.getCommentsForPhoto(photoId);
    }

    // USER + ADMIN: dodavanje komentara
    @PostMapping
    public ResponseEntity<CommentDto> addComment(@Valid @RequestBody CreateCommentRequest request,
                                                 Principal principal) {
        CommentDto created = commentService.addComment(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // USER (vlasnik) + ADMIN: brisanje komentara
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id,
                                              Principal principal) {

        String username = principal.getName();
        commentService.deleteComment(id, username);
        return ResponseEntity.noContent().build();
    }

}
