package com.example.fotolajk3.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class PhotoDto {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private String ownerUsername;
    private LocalDateTime createdAt;
}
