package com.gft.ms_doenca_sintoma.domain.model.Enum;

public enum TipoExame {

    // Baixa Complexidade
    PCR("PCR (Proteína C Reativa)", false),
    HEMOGRAMA("Hemograma Completo", false),
    GLICEMIA("Glicemia", false),
    COLESTEROL("Colesterol Total e Frações", false),
    TRIGLICERIDES("Triglicerídeos", false),
    FERRITININA("Ferritina", false), // Mantive a constante igual, corrigi a string
    URINA("Exame de Urina (EAS)", false),
    FEZES("Parasitológico de Fezes", false),
    ELETROCARDIOGRAMA("Eletrocardiograma (ECG)", false),
    RAIO_X("Raio-X", false),
    ULTRASSONOGRAFIA("Ultrassonografia", false),
    TESTE_ESFORCO("Teste de Esforço", false),

    // Alta Complexidade
    TOMOGRAFIA_COMPUTADORIZADA("Tomografia Computadorizada", true),
    RESSONANCIA_MAGNETICA("Ressonância Magnética", true),
    ANGIOGRAFIA("Angiografia", true),
    CINTILOGRAFIA("Cintilografia", true);

    private final String descricao;
    private final boolean altaComplexidade;

    TipoExame(String descricao, boolean altaComplexidade) {
        this.descricao = descricao;
        this.altaComplexidade = altaComplexidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isAltaComplexidade() {
        return altaComplexidade;
    }
}