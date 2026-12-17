package com.hbq.studyspringbootdemo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档全局配置。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("study-spring-boot-demo 接口文档")
                        .description("Controller 接口自动生成文档，供前端联调使用。")
                        .version("v1.0.0")
                        .contact(new Contact().name("后端开发团队")));
    }
}