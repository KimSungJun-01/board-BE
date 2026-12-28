package com.board.post.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.board.post.dto.GalleryResponse;
import com.board.post.service.GalleryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/galleries")
@RequiredArgsConstructor
public class GalleryController {

    private final GalleryService galleryService;

    @GetMapping
    public ResponseEntity<List<GalleryResponse>> getGalleries() {
        return ResponseEntity.ok(galleryService.getGalleries());
    }

    @GetMapping("/{code}")
    public ResponseEntity<GalleryResponse> getGallery(@PathVariable String code) {
        return ResponseEntity.ok(galleryService.getGallery(code));
    }
}
