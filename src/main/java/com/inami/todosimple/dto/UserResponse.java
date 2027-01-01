package com.inami.todosimple.dto;

import java.util.List;

public record UserResponse(Long id, String username, List tasks) {
}
