package com.nep.shiori.common.api;

import java.util.List;

public record PageResult<T>(
        List<T> items,
        Long total,
        Long page,
        Long size,
        Long totalPages) {

    public static <T> PageResult<T> of(List<T> items, Long total, Long page, Long size) {
        Long totalPages = size > 0 ? (total + size - 1) / size : 0;
        return new PageResult<>(items, total, page, size, totalPages);
    }

    public static <T> PageResult<T> empty(Long page, Long size) {
        return new PageResult<>(List.of(), 0L, page, size, 0L);
    }
}
