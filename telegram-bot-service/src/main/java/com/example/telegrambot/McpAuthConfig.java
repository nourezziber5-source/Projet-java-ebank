package com.example.telegrambot;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Configuration
public class McpAuthConfig {
    // customer-service and ebank-service only accept the BOT role on /mcp
    @Bean
    McpSyncHttpClientRequestCustomizer mcpBearer(
            @Value("${BOT_CLIENT_SECRET:local-demo-secret}") String secret) {
        var http = RestClient.create();
        return (builder, method, endpoint, body, context) -> {
            var form = new LinkedMultiValueMap<String, String>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", "ebank-bot");
            form.add("client_secret", secret);
            String token = http.post()
                    .uri("http://localhost:8180/realms/ebank/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                    .retrieve().body(JsonNode.class).path("access_token").asString();
            builder.header("Authorization", "Bearer " + token);
        };
    }
}
