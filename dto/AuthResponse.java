package com.pos.dto;

import com.pos.model.User;

public record AuthResponse(String jwt, String message, User user) {
}
