package com.piolet.piolet_whats.whatsapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WhatsAppConfig {

    @Bean
    RestClient whatsAppRestClient(
            @Value("${whatsapp.api.base-url:https://graph.facebook.com}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
