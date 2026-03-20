# Sistema de Gestão Hospitalar - Microsserviços

Este projeto é uma solução robusta para gerenciamento hospitalar baseada em arquitetura de microsserviços. O sistema gerencia desde o agendamento de consultas e exames até o diagnóstico clínico inteligente, com integração assíncrona, segurança via OAuth2 e observabilidade.

## arquitetura do Sistema

O projeto foi desacoplado em microsserviços especializados, utilizando o padrão **Database per Service** para garantir independência de dados.


## 🏛 Arquitetura do Sistema

O diagrama abaixo ilustra a comunicação entre os microsserviços, onde o Gateway atua como orquestrador principal e os serviços de domínio se comunicam via REST e Mensageria.

```text
       [ USUÁRIO (Web/Mobile) ]
                  │
                  ▼
    ┌───────────────────────────────────────────────────────────┐
    │                  API GATEWAY (:8081)                      │
    │        (Autenticação / Roteamento / Load Balancer)        │
    └─────────────────────────────┬─────────────────────────────┘
                                  │
          ┌───────────────────────┼───────────────────────┐
          ▼                       ▼                       ▼
 ┌──────────────────┐    ┌──────────────────┐    ┌──────────────────┐
 │ MS AGENDAMENTOS  │    │    MS CLÍNICA    │    │   MS CIRÚRGICO   │
 │     (:8084)      │───▶│     (:8083)      │◀───│     (:8082)      │
 │ (Fachada Agend.) │    │ (Regras Médicas) │    │ (Procedimentos)  │
 └──────────────────┘    └────────┬─────────┘    └────────┬─────────┘
          ┌───────────────────────│                       │
          │                       ▼                       │
          │              ┌──────────────────┐             │
          │              │    MS DOENÇAS    │             │
          │              │     (:8085)      │             │
          │              │ (Sintomas/Diag.) │             │
          │              └──────────────────┘             │
          │                                               │
          ▼              ┌──────────────────┐             ▼
          └───────────▶  │   MS PACIENTE    │◀───────────┘
                         │     (:8086)      │
                         │ (Dados Pessoais) │
                         └──────────────────┘

Legenda:
──▶ Fluxo aproximado de Requisições (REST/Feign)
```

### Catálogo de Serviços

| Serviço | Porta | Responsabilidade |
| --- | --- | --- |
| **Gateway** | `8081` | Ponto de entrada único, roteamento e autenticação (Resource Server). |
| **MS Cirúrgico** | `8082` | Gerencia exames laboratoriais, cirurgias e procedimentos de alta complexidade. |
| **MS Clínica** | `8083` | Lógica de atendimento médico, diagnósticos e gestão de médicos. |
| **MS Agendamentos** | `8084` | Fachada para o usuário marcar consultas/exames. Orquestra chamadas para Clínica/Cirúrgico. |
| **MS Doenças** | `8085` | Base de conhecimento que relaciona Sintomas ↔ Doenças ↔ Exames necessários. |
| **MS Paciente** | `8086` | Dados demográficos e histórico consolidado do paciente. |

---

## 🚀 Fluxos de Negócio Inteligentes

### 1. Agendamento Inteligente

O sistema evita conflitos e otimiza a agenda médica:

* Ao tentar agendar, o **MS Agendamentos** verifica a disponibilidade no serviço correspondente.
* **Auto-Cadastro de Paciente:** Se o paciente não existir no banco local da Clínica, o sistema busca ou cadastra automaticamente no **MS Paciente**.
* **Gestão de Conflitos:** Se o médico escolhido estiver ocupado, o sistema percorre a lista de especialistas disponíveis para sugerir um encaixe imediato. Se não houver vagas, retorna `409 Conflict`.
* **Exames:** Para exames (ex: Hemograma), se o horário estiver ocupado, a API sugere horários adjacentes.

### 2. Diagnóstico e Emergência Automatizada

Um dos diferenciais do projeto é a capacidade de reação a diagnósticos graves:

1. O médico/sistema envia os **sintomas** para o **MS Clínica**.
2. O serviço consulta o **MS Doenças** para cruzar sintomas com possíveis patologias.
3. **Classificação de Risco:**
* **Emergência + Alta Complexidade:** Se o quadro for grave e exigir procedimentos complexos, o sistema chama o **MS Cirúrgico** e **cria automaticamente a solicitação do procedimento**, retornando o ID para agendamento.
* **Alta Prioridade:** Solicita que o médico crie o procedimento manualmente.
* **Rotina:** Encaminha para o fluxo padrão de agendamento.

---

## 🛠 Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Framework:** Spring Boot 3.3.4
* **Mensageria:** RabbitMQ (Sincronização de eventos de deleção e consistência eventual).
* **Banco de Dados:** MySQL (Instâncias isoladas via Docker).
* **Segurança:** Keycloak (OIDC/OAuth2) integrado ao Spring Security.
* **Observabilidade:** Prometheus e Grafana.
* **Build:** Maven.
* **Containerização:** Docker e Docker Compose.

---

## ⚙️ Como Executar

O projeto é totalmente containerizado. Você precisará apenas do Docker e Docker Compose instalados.

1. **Clone o repositório:**
```bash
git clone https://git.gft.com/fpdv/microservice-hospitalar.git
cd microservice-hospitalar

```


2. **Suba o ambiente completo:**
   Este comando iniciará os bancos de dados, RabbitMQ, Keycloak, Prometheus, Grafana e todas as APIs.
```bash
docker-compose up -d --build

```


3. **Aguarde a inicialização:**
   Os serviços podem levar alguns minutos para estarem totalmente operacionais, especialmente o Keycloak e os Bancos de Dados na primeira execução.

---

## 🔐 Acesso e Autenticação (Keycloak)

O sistema possui um **Data Initializer** que pré-carrega usuários de teste no Keycloak. Utilize as credenciais abaixo para testar os diferentes perfis de acesso via Swagger ou Postman:

| Cargo (Role) | Client ID | Usuário | Senha | Descrição |
| --- | --- | --- | --- | --- |
| **ADMIN** | `client_app` | `admin` | `admin` | Acesso total a todos os endpoints e gestão. |
| **MEDICO** | `client_app` | `medico` | `medico` | Cria procedimentos complexos e atende consultas. |
| **USER** | `client_app` | `user` | `user` | Apenas agendamento e visualização própria. |

> **Nota:** O fluxo de autenticação é `password` grant type para facilitar os testes via API.

---

## 📚 Documentação da API

A documentação é gerada automaticamente via **Swagger/OpenAPI** e centralizada pelo Gateway.

* **Swagger UI (Centralizado):** [http://localhost:8081/swagger-ui.html](https://www.google.com/search?q=http://localhost:8081/swagger-ui.html)
* **Agendamentos:** [http://localhost:8081/swagger-ui/index.html?urls.primaryName=Agendamentos](https://www.google.com/search?q=http://localhost:8081/swagger-ui.html)
* **Clínica:** [http://localhost:8081/swagger-ui/index.html?urls.primaryName=Clínica](https://www.google.com/search?q=http://localhost:8081/swagger-ui.html)

---

## 📊 Observabilidade

Métricas da aplicação podem ser visualizadas através do Prometheus e Grafana configurados no Compose.

* **Prometheus:** `http://localhost:9090`
* **Grafana:** `http://localhost:3000`

---

## 🧪 Estrutura dos Dados (Exemplo)

Exemplo de payload para **Atendimento/Diagnóstico**:

```json
{
  "cpfPaciente": "123.123.123-12",
  "sintomas": [
    "dor no peito",
    "falta de ar",
    "tontura"
  ]
}

```

*Se a gravidade for alta, a resposta conterá um `idProcedimento` gerado automaticamente pelo MS Cirúrgico.*
Entendido! Vamos completar o README para deixá-lo com "cara de portfólio profissional", adicionando os exemplos de resposta (que mostram a lógica inteligente do sistema), uma lista dos principais Endpoints para teste rápido e a conclusão com os desafios extras que você superou.

---

### Exemplo de Resposta (Diagnóstico com Procedimento Automático):

O sistema analisou os sintomas, identificou risco de **Infarto** (Alta Gravidade) e já agendou um procedimento no **MS Cirúrgico**.

```yaml
{
  "gravidade": "EMERGENCIA",
  "examesNecessarios": [
    "RESSONANCIA_MAGNETICA",
    "TOMOGRAFIA"
  ],
  "possiveisSintomas": [
    {
      "DoençaX": 5,
      "DoençaY": 3,
      "DoencaZ": 1
    }
  ],
  "mensagem": "Procedimentos criados automaticamente. Acesse o painel e confirme horários para os IDs: PROC-34S49F, PROC-66849G"
}
```

---

## 📡 Principais Endpoints (Cheat Sheet)

Abaixo estão as rotas principais para testar o fluxo completo do sistema.

### 1. MS Agendamentos (`:8084`)

| Método | Rota                             | Descrição                                                                                                               |
| --- |----------------------------------|-------------------------------------------------------------------------------------------------------------------------|
| `POST` | `/api/consulta/marcar`           | Tenta agendar uma consulta. Verifica conflitos e médicos disponíveis.                                                   |
| `POST` | `/api/exames/marcar`             | Tenta agendar um exame de rotina.                                                                                       |


### 2. MS Clínica (`:8083`)

| Método | Rota | Descrição |
|--------| --- | --- |
| `POST` | `/api/clinica/realizar-consulta` | Verifica possíveis doenças para o paciente e já marca exames conforme a gravidade e complexidade do exame/procedimento. |

### 3. MS Cirúrgico (`:8082`)

| Método | Rota                        | Descrição                                                                                  |
| --- |-----------------------------|--------------------------------------------------------------------------------------------|
| `POST` | `/api/procedimentos/criar`  | Cria um exame no banco para o paciente marcar horário, necessário ROLE de MEDICO ou acima. |
| `POST` | `/api/procedimentos/marcar` | Marca data e hora para um exame/procedimento ja criado por um medico posteriormente.       |
---

## 🏆 Desafios e "Exceeds" Implementados

Este projeto foi desenvolvido superando os requisitos básicos do desafio proposto, implementando funcionalidades avançadas de arquitetura de software:

* [ ] **Java Mailer:**
* [x] **Observabilidade Completa:**
* [x] **Containerização Total:** 
* [ ] **Cache com Redis:** 

---

## 🤝 Contribuição

1. Faça o *fork* do projeto
2. Crie uma *branch* para sua feature (`git checkout -b feature/nova-feature`)
3. Faça o *commit* (`git commit -m 'Adicionando nova feature'`)
4. Faça o *push* (`git push origin feature/nova-feature`)
5. Abra um *Pull Request*

---

**Desenvolvido por [Felipe Pereira Da Silva - FPDV]** - *Java Software Engineer*