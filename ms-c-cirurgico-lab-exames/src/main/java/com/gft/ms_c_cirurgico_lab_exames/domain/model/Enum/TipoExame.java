package com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum;

public enum TipoExame {

    PCR("Proteína C-Reativa", false),
    HEMOGRAMA("Hemograma Completo", false),
    GLICEMIA("Glicemia", false),
    COLESTEROL("Colesterol Total e Frações", false),
    TRIGLICERIDES("Triglicérides", false),
    URINA("Exame de Urina (EAS)", false),
    FEZES("Exame Parasitológico de Fezes", false),
    ELETROCARDIOGRAMA("Eletrocardiograma (ECG)", false),
    RAIO_X("Raio-X (Radiografia)", false),
    ULTRASSONOGRAFIA("Ultrassonografia", false),
    TESTE_ESFORCO("Teste Ergométrico (Esforço)", false),

    TOMOGRAFIA_COMPUTADORIZADA("Tomografia Computadorizada", true),
    RESSONANCIA_MAGNETICA("Ressonância Magnética", true),
    ANGIOGRAFIA("Angiografia", true),
    CINTILOGRAFIA("Cintilografia", true);

    private final String descricao;
    private final boolean altaComplexidade; // Dei um nome sugestivo para o boolean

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
