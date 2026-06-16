package com.techie.microservices.project.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI projectServiceAPI() {
        return new OpenAPI()
                .info(new Info().title("Project Service API")
                        .description("This is the REST API for DevForge Project Service")
                        .version("v1.0.0")
                        .license(new License().name("Apache 2.0")))
                .externalDocs(new ExternalDocumentation()
                        .description("DevForge Project Service Documentation")
                        .url("https://devforge.com/docs/project-service"));
    }
}
