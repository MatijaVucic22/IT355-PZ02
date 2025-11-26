package com.example.fotolajk3.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePhotoRequest {

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String imageUrl; // za sad url / path kao string
}
