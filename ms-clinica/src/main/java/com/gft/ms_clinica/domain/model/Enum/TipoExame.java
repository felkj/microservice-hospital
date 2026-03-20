package com.gft.ms_clinica.domain.model.Enum;

public enum TipoExame {

    PCR(false),
    HEMOGRAMA(false),
    GLICEMIA(false),
    COLESTEROL(false),
    TRIGLICERIDES(false),
    URINA(false),
    FEZES(false),
    ELETROCARDIOGRAMA(false),
    RAIO_X(false),
    ULTRASSONOGRAFIA(false),
    TESTE_ESFORCO(false),

    TOMOGRAFIA_COMPUTADORIZADA(true),
    RESSONANCIA_MAGNETICA(true),
    ANGIOGRAFIA(true),
    CINTILOGRAFIA(true);

    private final boolean altaComplexidade;

    TipoExame(boolean altaComplexidade) {
        this.altaComplexidade = altaComplexidade;
    }

    public boolean isAltaComplexidade() {
        return altaComplexidade;
    }
}
