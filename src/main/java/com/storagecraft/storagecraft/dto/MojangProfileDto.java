package com.storagecraft.storagecraft.dto;

public record MojangProfileDto(String id, String name) {

    public String getAvatarUrl() {
        return "https://mc-heads.net/avatar/" + id + "/64";
    }
}