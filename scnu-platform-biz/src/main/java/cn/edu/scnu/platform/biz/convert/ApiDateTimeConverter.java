package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.common.constant.CommonConstants;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * API 时间转换工具。
 *
 * @author Jesse Zen
 */
public final class ApiDateTimeConverter {

    private static final ZoneId DEFAULT_ZONE_ID = ZoneId.of(CommonConstants.DEFAULT_TIME_ZONE);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private ApiDateTimeConverter() {
    }

    public static String format(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atZone(DEFAULT_ZONE_ID).format(DATE_TIME_FORMATTER);
    }
}
