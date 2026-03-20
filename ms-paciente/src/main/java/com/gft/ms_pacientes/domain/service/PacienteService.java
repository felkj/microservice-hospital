package com.gft.ms_pacientes.domain.service;

import com.gft.ms_pacientes.domain.dto.request.PacienteDTO;
import com.gft.ms_pacientes.domain.model.Paciente;
import com.gft.ms_pacientes.domain.repository.PacienteRepository;
import com.gft.ms_pacientes.exceptions.ResourceAlreadyExists;
import com.gft.ms_pacientes.exceptions.ResourceNotFound;
import com.gft.ms_pacientes.mapper.PacienteMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    @Autowired
    PacienteMapper pacienteMapper;

    @Autowired
    PacienteRepository pacienteRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public Paciente buscarPorId(String id){
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Paciente não encontrado na base de dados."));
        return paciente;
    }

    public Optional<Paciente> buscarPorCpf(String cpf){
        Optional<Paciente> paciente = pacienteRepository.findByCpf(cpfFormatter(cpf));
        if(paciente.isEmpty()){
            throw new ResourceNotFound("Paciente de CPF "+cpf+" não encontrado na base de dados.");
        }
        return paciente;
    }

    public List<Paciente> listarTodos(){
        return pacienteRepository.findAll();
    }


    public Paciente salvarPaciente(PacienteDTO dto){
        Optional<Paciente> paciente = pacienteRepository.findByCpf(cpfFormatter(dto.cpf()));
        if(paciente.isPresent()){
            throw new ResourceAlreadyExists("Paciente com CPF "+ dto.cpf() + " já existe.");
        }
        Paciente save = new Paciente();
        save.setNome(dto.nome());
        save.setCpf(dto.cpf());
        save.setDataNascimento(parseDate(formatDate(dto.dataNascimento())));
        save.setSexo(dto.sexo());
        return pacienteRepository.save(save);
    }

    @Transactional
    public Paciente atualizarPacienteCompleto(String id, PacienteDTO dto) {
        Paciente paciente = buscarPorId(id);

        validarDuplicidadeCpf(dto.cpf(), id);

        paciente.setNome(dto.nome());
        paciente.setCpf(dto.cpf());

        paciente.setDataNascimento(parseDate(formatDate(dto.dataNascimento())));

        paciente.setSexo(dto.sexo());

        return pacienteRepository.save(paciente);
    }
    @Transactional
    public Paciente atualizarPacienteParcial(String id, PacienteDTO dto) {
        Paciente paciente = buscarPorId(id);

        if (dto.nome() != null && !dto.nome().isBlank()) {
            paciente.setNome(dto.nome());
        }
        if (dto.cpf() != null && !dto.cpf().isBlank()) {
            validarDuplicidadeCpf(dto.cpf(), id);
            paciente.setCpf(dto.cpf());
        }
        if (dto.dataNascimento() != null) {
            paciente.setDataNascimento(parseDate(formatDate(dto.dataNascimento())));
        }
        if (dto.sexo() != null) {
            paciente.setSexo(dto.sexo());
        }
        return pacienteRepository.save(paciente);
    }

    public void deletarPaciente(String id){
        Paciente paciente = buscarPorId(id);
        pacienteRepository.delete(paciente);
    }

    private static String cpfFormatter(String cpf){
        for(char c : cpf.toCharArray()){
            if(Character.isLetter(c)){
                throw new IllegalArgumentException("O CPF deve ser composto apenas de números");
            }
        }
        return cpf.trim().replace(".", "").replace("-","");
    }

    private void validarDuplicidadeCpf(String novoCpf, String idDoPacienteSendoEditado) {
        String cpfFormatted = cpfFormatter(novoCpf);
        Optional<Paciente> donoDoCpf = pacienteRepository.findByCpf(cpfFormatted);

        if (donoDoCpf.isPresent()) {
            if (!donoDoCpf.get().getId().equals(idDoPacienteSendoEditado)) {
                throw new ResourceAlreadyExists("Já existe outro paciente cadastrado com o CPF: " + novoCpf);
            }
        }
    }

    private static LocalDate parseDate(String data) {
        return LocalDate.parse(data, DATE_FORMATTER);
    }
    private static String formatDate(LocalDate data) {
        return data.format(DATE_FORMATTER);
    }

}
