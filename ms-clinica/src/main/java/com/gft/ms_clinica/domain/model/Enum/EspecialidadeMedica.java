package com.gft.ms_clinica.domain.model.Enum;

public enum EspecialidadeMedica {

    CLINICO_GERAL("Clínico Geral", "Dr. Roberto Almeida"),
    CARDIOLOGIA("Cardiologia", "Dra. Fernanda Costa"),
    ENDOCRINOLOGIA("Endocrinologia", "Dr. Carlos Eduardo Rocha"),
    GASTROENTEROLOGIA("Gastroenterologia", "Dra. Mariana Santos"),
    HEMATOLOGIA("Hematologia", "Dr. Felipe Moreira"),
    INFECTOLOGIA("Infectologia", "Dra. Juliana Pereira"),
    NEFROLOGIA("Nefrologia", "Dr. Gustavo Henrique Silva"),
    PNEUMOLOGIA("Pneumologia", "Dra. Camila Ferreira"),
    REUMATOLOGIA("Reumatologia", "Dr. André Martins"),
    DERMATOLOGIA("Dermatologia", "Dra. Beatriz Oliveira"),
    NEUROLOGIA("Neurologia", "Dr. Ricardo Souza"),
    ONCOLOGIA("Oncologia", "Dra. Renata Lima"),

    CIRURGIA_GERAL("Cirurgia Geral", "Dr. Marcelo Gomes"),
    ORTOPEDIA("Ortopedia", "Dr. Thiago Rodrigues"),
    NEUROCIRURGIA("Neurocirurgia", "Dra. Vanessa Cardoso"),
    UROLOGIA("Urologia", "Dr. Lucas Barbosa"),
    GINECOLOGIA_E_OBSTETRICIA("Ginecologia e Obstetrícia", "Dra. Cláudia Mendes"),

    RADIOLOGIA("Radiologia", "Dr. Paulo César Junior"),
    PATOLOGIA("Patologia", "Dra. Patrícia Dias"),
    MEDICINA_NUCLEAR("Medicina Nuclear", "Dr. Fernando Ribeiro"),
    ANESTESIOLOGIA("Anestesiologia", "Dra. Aline Teixeira"),

    PSIQUIATRIA("Psiquiatria", "Dr. João Pedro Nogueira"),
    PEDIATRIA("Pediatria", "Dra. Larisa Farias"),
    OFTALMOLOGIA("Oftalmologia", "Dr. Rafael Azevedo"),
    OTORRINOLARINGOLOGIA("Otorrinolaringologia", "Dra. Bianca Carvalho"),
    MEDICINA_DO_TRABALHO("Medicina do Trabalho", "Dr. Sérgio Viana");

    private final String descricao;
    private final String nomeMedico;

    EspecialidadeMedica(String descricao, String nomeMedico) {
        this.descricao = descricao;
        this.nomeMedico = nomeMedico;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getNomeMedico() {
        return nomeMedico;
    }
}
