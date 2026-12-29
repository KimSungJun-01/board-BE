package com.board.post.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.board.post.domain.Gallery;

public interface GalleryRepository extends JpaRepository<Gallery, Long> {

    Optional<Gallery> findByCode(String code);
}
