package com.time.documentaccess.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI api(){
        return new OpenAPI().info(new Info().title("Document Access Control API").version("1.0.0")
                .description("Backend APIs for document upload, access requests, approval and protected downloads."))
            .components(new Components().addSecuritySchemes("csrfHeader",new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.HEADER).name("X-XSRF-TOKEN")))
            .addSecurityItem(new SecurityRequirement().addList("csrfHeader"));
    }
}
