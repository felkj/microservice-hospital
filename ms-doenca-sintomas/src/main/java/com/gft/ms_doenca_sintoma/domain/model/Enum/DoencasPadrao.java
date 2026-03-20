package com.gft.ms_doenca_sintoma.domain.model.Enum;

public enum DoencasPadrao {
    GRIPE("Gripe"),
    DENGUE("Dengue"),
    COVID("Covid"),
    DIABETES("Diabetes"),
    HIPERTENSAO("Hipertensão"),
    ASMA("Asma"),
    PNEUMONIA("Pneumonia"),
    TUBERCULOSE("Tuberculose"),
    GASTRITE("Gastrite"),
    DEPRESSAO("Depressão"),
    ANSIEDADE("Ansiedade"),
    ENXAQUECA("Enxaqueca"),
    OTITE("Otite"),
    CONJUNTIVITE("Conjuntivite"),
    CATAPORA("Catapora"),
    SARAMPO("Sarampo"),
    ZIKA("Zika"),
    CHIKUNGUNYA("Chikungunya"),
    ANEMIA("Anemia"),
    ARTRITE("Artrite"),
    OSTEOPOROSE("Osteoporose"),
    SINUSITE("Sinusite"),
    BRONQUITE("Bronquite"),
    ALZHEIMER("Alzheimer"),
    PARKINSON("Parkinson"),
    LUPUS("Lúpus"),
    HERPES("Herpes"),
    GLAUCOMA("Glaucoma"),
    RINITE("Rinite"),
    HEPATITE("Hepatite"),
    CAXUMBA("Caxumba"),
    RUBEOLA("Rubéola");

    private final String nome;

    DoencasPadrao(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
