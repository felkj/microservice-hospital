package com.gft.ms_exames_consultas.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String clientId;
    private String user;
    private String password;
    private String grantType;
}
