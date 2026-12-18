package com.example.smartsocietymcp.dto;

import java.time.LocalDateTime;

public record SocietyResponse(
        Long id,
        String code,
        String name,
        String address,
        LocalDateTime createdAt
) {
}
