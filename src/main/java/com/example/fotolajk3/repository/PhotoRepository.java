package com.example.fotolajk3.repository;

import com.example.fotolajk3.model.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    List<Photo> findByUserUsername(String username);
}
