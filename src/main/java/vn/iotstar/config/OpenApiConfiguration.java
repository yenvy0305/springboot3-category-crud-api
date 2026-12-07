package vn.iotstar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI categoryApiDocumentation() {
        return new OpenAPI().info(new Info()
                .title("Category CRUD API")
                .description("REST API quản lý Category theo bài hướng dẫn Spring Boot 3")
                .version("1.0.0"));
    }
}
