package com.gft.gateway_hospitalar.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.gft.gateway_hospitalar.dto.model.User;
import com.gft.gateway_hospitalar.dto.response.TokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/gateway")
public class TokenController {

    private final WebClient webClient;
    private final String keycloakUrl;

    public TokenController(WebClient.Builder webClientBuilder,
                       @Value("${keycloak.url}") String keycloakUrl) {
        this.webClient = webClientBuilder.build();
        this.keycloakUrl = keycloakUrl;
    }

    @PostMapping("/token")
    public Mono<TokenResponse> getToken(User user) {
        return webClient.post()
                .uri(keycloakUrl + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("client_id", user.getClientId())
                        .with("username", user.getUser())
                        .with("password", user.getPassword())
                        .with("grant_type", user.getGrantType()))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(jsonNode -> {
                    // Extrai o token e cria o seu objeto de resposta
                    String accessToken = jsonNode.path("access_token").asText();
                    return new TokenResponse(accessToken);
                });
    }


}
