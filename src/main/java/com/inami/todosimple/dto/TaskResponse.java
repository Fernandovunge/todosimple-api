package com.inami.todosimple.dto;

import com.inami.todosimple.models.User;

public record TaskResponse(String title, String description, User user) {
}
