package com.example.fotolajk3.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class CommentDto {
    private Long id;
    private String content;
    private String authorUsername;
    private Long photoId;
    private LocalDateTime createdAt;
}
