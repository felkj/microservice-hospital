package com.gft.ms_c_cirurgico_lab_exames.controller;

import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.TokenResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.User;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/token")
public class TokenController {

    @Autowired
    private TokenService tokenService;

    @PostMapping
    public ResponseEntity<TokenResponse> tokenBearer(@RequestBody User user){
        return ResponseEntity.ok().body(tokenService.getToken(user));
    }

}
