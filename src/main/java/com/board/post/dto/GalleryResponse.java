package com.board.post.dto;

import com.board.post.domain.Gallery;

public record GalleryResponse(Long id, String code, String name, String description) {

    public static GalleryResponse from(Gallery gallery) {
        return new GalleryResponse(gallery.getId(), gallery.getCode(), gallery.getName(), gallery.getDescription());
    }
}
