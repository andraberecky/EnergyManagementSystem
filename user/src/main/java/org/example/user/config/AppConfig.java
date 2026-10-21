package org.example.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

    @Bean
    public RestClient deviceClient(@Value("${device.service.url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }
}