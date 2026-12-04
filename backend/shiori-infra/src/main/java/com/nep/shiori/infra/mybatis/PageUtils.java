package com.nep.shiori.infra.mybatis;

import java.util.List;
import java.util.function.Function;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nep.shiori.common.api.PageQuery;
import com.nep.shiori.common.api.PageResult;

public final class PageUtils {

    private PageUtils() {
    }

    public static <T> Page<T> toPage(PageQuery query) {
        return Page.of(query.getPage(), query.getSize());
    }

    public static <T> List<T> selectLimit(BaseMapper<T> mapper, Wrapper<T> wrapper, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Page<T> page = Page.of(1, limit, false);
        return mapper.selectPage(page, wrapper).getRecords();
    }

    public static <T> PageResult<T> of(IPage<T> page) {
        return PageResult.of(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }

    public static <S, T> PageResult<T> of(IPage<S> page, Function<S, T> mapper) {
        List<T> items = page.getRecords().stream().map(mapper).toList();
        return PageResult.of(
                items,
                page.getTotal(),
                page.getCurrent(),
                page.getSize());
    }
}
