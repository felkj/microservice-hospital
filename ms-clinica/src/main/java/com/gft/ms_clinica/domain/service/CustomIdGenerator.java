package com.gft.ms_clinica.domain.service;

import java.security.SecureRandom;
import java.util.UUID;

public final class CustomIdGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CustomIdGenerator() {throw new UnsupportedOperationException("Utility class");}

    public static String gerarIdConsulta(){
        return "CONS-" + gerarCodigo();
    }
    public static String gerarCrmMedico(){
        return "CRM/SP " + gerarCodigoNumerico(6);
    }

    private static String gerarCodigo(){
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }

    public static String gerarCodigoNumerico(int tamanho) {
        StringBuilder sb = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            sb.append(RANDOM.nextInt(10)); // 0 a 9
        }
        return sb.toString();
    }

}
