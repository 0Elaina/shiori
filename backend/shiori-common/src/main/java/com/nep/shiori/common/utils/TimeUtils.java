package com.nep.shiori.common.utils;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class TimeUtils {
    private TimeUtils() {
    }

    public static OffsetDateTime utcNow() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
