package cn.edu.scnu.platform.infra.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置。
 *
 * @author Jesse Zen
 */
@Configuration
@MapperScan("cn.edu.scnu.platform.biz.dao")
public class MybatisConfig {
}
