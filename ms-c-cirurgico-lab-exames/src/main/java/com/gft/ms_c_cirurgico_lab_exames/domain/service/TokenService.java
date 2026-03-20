package com.gft.ms_c_cirurgico_lab_exames.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.TokenResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class TokenService {

    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;

    public TokenResponse getToken(User user){
        HttpHeaders headers = new HttpHeaders();
        RestTemplate rt = new RestTemplate();

        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

        formData.add("client_id", user.getClientId());
        formData.add("username", user.getUser());
        formData.add("password", user.getPassword());
        formData.add("grant_type", user.getGrantType());

        HttpEntity<MultiValueMap<String, String>> entity =
                new HttpEntity<MultiValueMap<String, String>>(formData, headers);

        var result = rt.postForEntity(keycloakUrl+"/protocol/openid-connect/token", entity, JsonNode.class);

        String response = result.getBody().get("access_token").asText();
        return new TokenResponse(response);
    }

}
