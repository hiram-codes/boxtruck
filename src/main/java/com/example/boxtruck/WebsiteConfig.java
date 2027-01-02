package com.example.boxtruck;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Online, Spring Boot also serves the finished website. React shows the right
// page for /admin and /privacy, so those need to return the same index.html.
@Configuration
public class WebsiteConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/admin").setViewName("forward:/index.html");
        registry.addViewController("/privacy").setViewName("forward:/index.html");
    }
}
