package com.jobconnect.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI myCustomAPI()
    {
        return new OpenAPI().info(
                new Info().title("Job Connect Platform").description("Find jobs easily.")
        )
                //.servers()
                .tags(Arrays.asList(new Tag().name("Auth APIs")));
    }
}
