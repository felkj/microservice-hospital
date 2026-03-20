package com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum;

public enum Gravidade {

    BAIXA(1),
    NORMAL(2),
    ALTA(3),
    EMERGENCIA(4);

    private final int peso;

    Gravidade(int peso) {
        this.peso = peso;
    }

    public int getPeso() {
        return peso;
    }

    public static Gravidade fromMedia(double media) {
        if (media <= 1.5) return BAIXA;
        if (media <= 2.5) return NORMAL;
        if (media <= 3.5) return ALTA;
        return EMERGENCIA;
    }

}
