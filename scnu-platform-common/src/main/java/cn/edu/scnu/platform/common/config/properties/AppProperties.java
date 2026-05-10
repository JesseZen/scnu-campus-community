package cn.edu.scnu.platform.common.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 应用级基础配置。
 *
 * @author Jesse Zen
 */
@ConfigurationProperties(prefix = "scnu.app")
public class AppProperties {

    private String name;
    private String env;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }
}
