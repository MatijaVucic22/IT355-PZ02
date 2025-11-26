package com.example.fotolajk3.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String content;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // ko je napisao komentar

    @ManyToOne
    @JoinColumn(name = "photo_id")
    private Photo photo; // na koju sliku se odnosi

    private LocalDateTime createdAt = LocalDateTime.now();
}
