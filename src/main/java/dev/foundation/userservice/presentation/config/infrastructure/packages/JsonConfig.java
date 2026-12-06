package dev.foundation.userservice.presentation.config.infrastructure.packages;

import dev.foundation.userservice.application.ports.JsonPort;
import dev.foundation.userservice.infrastructure.packages.Json;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JsonConfig {

    @Bean
    public JsonPort jsonPort() {
        return new Json();
    }
}
