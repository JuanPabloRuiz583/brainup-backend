package br.com.fiap.brainup.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        // fronts conhecidos
                        .allowedOrigins("http://localhost:5173", "http://localhost:3000")
                        // e qualquer outro (útil em dev). Use patterns no Spring 6+/Boot 3+
                        .allowedOriginPatterns("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                        .allowedHeaders("*")
                        .exposedHeaders("Content-Type")
                        .allowCredentials(true)
                        .maxAge(3600); // cache do preflight (1h)
            }
        };
    }
}
