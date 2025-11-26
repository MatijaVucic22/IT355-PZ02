package com.example.fotolajk3.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePhotoRequest {
    private String title;
    private String description;
    private String imageUrl;
}
