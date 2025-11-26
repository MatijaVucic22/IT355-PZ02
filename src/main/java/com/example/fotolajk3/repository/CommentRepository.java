package com.example.fotolajk3.repository;

import com.example.fotolajk3.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPhotoId(Long photoId);
}
