package com.dfl.aihrsystem.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.dfl.aihrsystem.mapper")
public class MyBatisConfig {
}
