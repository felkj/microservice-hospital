package com.gft.ms_c_cirurgico_lab_exames.domain.service;

import java.util.UUID;

public final class CustomIdGenerator {

    private CustomIdGenerator() {throw new UnsupportedOperationException("Utility class");}

    public static String gerarIdExame(){
        return "EXAM-" + gerarCodigo();
    }
    public static String gerarIdProc(){
        return "PROC-" + gerarCodigo();
    }

    private static String gerarCodigo(){
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
    }

}
