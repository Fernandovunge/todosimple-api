package com.inami.todosimple.dto;

import com.inami.todosimple.models.User;

public record TaskRequest(Long id, String title, String description, User user) {
}
