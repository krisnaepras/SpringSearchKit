package io.github.springsearchkit.rest.config;

import io.github.springsearchkit.core.config.SearchKitProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SearchKitProperties properties;

    public WebConfig(SearchKitProperties properties) {
        this.properties = properties;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // Base path dikonfigurasi via application.yaml
    }
}
