package com.upifraud.platform.transaction;

import java.util.List;
import org.springframework.data.domain.Page;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements,
        int totalPages, String sortBy, String sortDirection) {
    static <S, T> PageResponse<T> from(Page<S> result, List<T> content,
            String sortBy, String sortDirection) {
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), sortBy, sortDirection);
    }
}
