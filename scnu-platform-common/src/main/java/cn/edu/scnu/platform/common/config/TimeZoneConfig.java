package cn.edu.scnu.platform.common.config;

import cn.edu.scnu.platform.common.constant.CommonConstants;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

/**
 * 应用默认时区配置。
 *
 * @author Jesse Zen
 */
@Configuration
public class TimeZoneConfig {

    public TimeZoneConfig() {
        TimeZone.setDefault(TimeZone.getTimeZone(CommonConstants.DEFAULT_TIME_ZONE));
    }
}
