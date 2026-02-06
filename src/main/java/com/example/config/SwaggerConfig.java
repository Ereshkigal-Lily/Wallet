package com.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {


    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trust Wallet API")
                        .description("类 Trust Wallet 虚拟钱包后端 API 文档")
                        .version("1.0.0"))
                // 🌍 服务器地址
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("本地环境"),
                        new Server().url("https://api.example.com").description("生产环境")
                ))

                // 🔐 全局安全要求
                .addSecurityItem(new SecurityRequirement().addList("Authorization"))

                // 🔐 安全方案定义
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Authorization",
                                new SecurityScheme()
                                        .name("Authorization")           // 请求头名称
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .description("请输入 Sa-Token,格式: token值 (无需Bearer前缀)")
                                        .scheme("bearer")));
    }}