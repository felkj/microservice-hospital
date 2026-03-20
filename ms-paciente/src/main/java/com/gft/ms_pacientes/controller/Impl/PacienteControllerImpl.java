package com.gft.ms_pacientes.controller.Impl;

import com.gft.ms_pacientes.domain.dto.request.PacienteDTO;
import com.gft.ms_pacientes.domain.model.Paciente;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Pacientes", description = "Endpoints responsáveis pelo gerenciamento, busca e cadastro de pacientes.")
public interface PacienteControllerImpl {

    @Operation(summary = "Buscar Paciente por ID", description = "Recupera os detalhes de um paciente específico através do seu identificador único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente encontrado com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado (Requer roles: ADMIN, USER ou MEDICO)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<Paciente> buscarPorId(
            @Parameter(description = "ID único do paciente", required = true, example = "64f0c2a...") String id
    );


    @Operation(summary = "Buscar Paciente por CPF", description = "Localiza um paciente através do número de CPF.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "404", description = "CPF não encontrado na base de dados", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<?> buscarPorCpf(
            @Parameter(description = "CPF do paciente (somente números ou formatado)", required = true, example = "12345678900") String cpf
    );


    @Operation(summary = "Listar todos os pacientes", description = "Retorna uma lista completa de todos os pacientes cadastrados no sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista recuperada com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<?> listarTodos();


    @Operation(summary = "Cadastrar novo paciente", description = "Cria um novo registro de paciente no sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente salvo com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "409", description = "Conflito: CPF já cadastrado no sistema", content = @Content),
            @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos no corpo da requisição", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado (Apenas ADMIN ou MEDICO)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<Paciente> salvarPaciente(
            @RequestBody(description = "Dados do paciente para criação", required = true) PacienteDTO dto
    );


    @Operation(summary = "Atualização Parcial (PATCH)", description = "Atualiza apenas os campos fornecidos. Campos não enviados ou nulos serão ignorados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente atualizado com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado para o ID informado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflito: Tentativa de atualizar para um CPF já existente", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a ADMIN", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<Paciente> updatePacienteParcial(
            @Parameter(description = "ID do paciente a ser atualizado", required = true) String id,
            @RequestBody(description = "Campos a serem atualizados", required = true) PacienteDTO dto
    );


    @Operation(summary = "Atualização Completa (PUT)", description = "Substitui todos os dados do paciente. Atenção: Campos não enviados podem ser resetados dependendo da lógica do serviço.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente atualizado com sucesso",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Paciente.class))),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflito de CPF", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a ADMIN", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<Paciente> updatePacienteCompleto(
            @Parameter(description = "ID do paciente", required = true) String id,
            @RequestBody(description = "Novos dados completos do paciente", required = true) PacienteDTO dto
    );


    @Operation(summary = "Excluir Paciente", description = "Remove permanentemente um paciente da base de dados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Paciente excluído com sucesso (Sem conteúdo)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a ADMIN", content = @Content),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado.", content = @Content)
    })
    ResponseEntity<Void> deletePaciente(
            @Parameter(description = "ID do paciente a ser excluído", required = true) String id
    );

}
