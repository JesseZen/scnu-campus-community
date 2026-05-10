package cn.edu.scnu.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * SCNU平台启动入口。
 *
 * @author Jesse Zen
 */
@SpringBootApplication(scanBasePackages = "cn.edu.scnu.platform")
@ConfigurationPropertiesScan(basePackages = "cn.edu.scnu.platform")
public class ScnuPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScnuPlatformApplication.class, args);
    }
}
