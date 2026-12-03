package com.nep.shiori.infra.redis;

public final class RedisKeyUtils {
    private RedisKeyUtils() {
    }

    private static final String PREFIX = "shiori";
    private static final String DELIMITER = ":";

    public static String of(String... parts) {
        return PREFIX + DELIMITER + String.join(DELIMITER, parts);
    }
}
