package com.taskflow.backend.dto.response;

import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        int page,
        int limit,
        long total,
        int totalPages
) {
    public static <T> PagedResponse<T> of(org.springframework.data.domain.Page<T> page, int limit) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber() + 1,   // convert to 1-based
                limit,
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
