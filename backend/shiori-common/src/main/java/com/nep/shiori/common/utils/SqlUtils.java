package com.nep.shiori.common.utils;

import org.springframework.util.StringUtils;

public final class SqlUtils {

    private static final String ILIKE_SQL_TEMPLATE = "%s ILIKE {0} ESCAPE '!'";

    private SqlUtils() {
    }

    public static String escapeLike(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return "";
        }
        return keyword.strip()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    public static String toContainsLikePattern(String keyword) {
        return "%" + escapeLike(keyword) + "%";
    }

    public static String ilikeSql(String column) {
        return ILIKE_SQL_TEMPLATE.formatted(column);
    }
}
