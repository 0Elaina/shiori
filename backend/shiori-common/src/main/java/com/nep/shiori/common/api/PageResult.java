package com.nep.shiori.common.api;

import java.util.List;

public record PageResult<T>(
        List<T> items,
        Long total,
        Long page,
        Long size) {

    public static <T> PageResult<T> of(List<T> items, Long total, Long page, Long size) {
        return new PageResult<>(items, total, page, size);
    }

    public static <T> PageResult<T> empty(Long page, Long size) {
        return new PageResult<>(List.of(), 0L, page, size);
    }
}
