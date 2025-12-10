package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.Consulta;
import com.ProjetoExtensao.Projeto.models.Exame;
import com.ProjetoExtensao.Projeto.models.Paciente;
import com.ProjetoExtensao.Projeto.models.ProntuarioMedico;
import com.ProjetoExtensao.Projeto.models.ResponsavelSaude;
import com.ProjetoExtensao.Projeto.repositorios.ProntuarioRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ProntuarioService {
    private ProntuarioRepositorio prontuarioRepositorio;
    private PacienteService pacienteService;

    public ProntuarioMedico criarOuBuscarProntuario(Long pacienteId) {
        Optional<ProntuarioMedico> prontuarioOpt = prontuarioRepositorio.findByPacienteId(pacienteId);
        if (prontuarioOpt.isPresent()) {
            return prontuarioOpt.get();
        }
        
        Paciente paciente = pacienteService.findAllPacientes().stream()
                .filter(p -> p.getId().equals(pacienteId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));
        
        ProntuarioMedico prontuario = new ProntuarioMedico(paciente);
        return prontuarioRepositorio.save(prontuario);
    }

    public ProntuarioMedico buscarPorPaciente(Paciente paciente) {
        return prontuarioRepositorio.findByPaciente(paciente)
                .orElseGet(() -> {
                    ProntuarioMedico novo = new ProntuarioMedico(paciente);
                    return prontuarioRepositorio.save(novo);
                });
    }

    public ProntuarioMedico buscarPorPacienteId(Long pacienteId) {
        return prontuarioRepositorio.findByPacienteId(pacienteId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
    }

    @Transactional
    public void adicionarConsulta(Long prontuarioId, Consulta consulta) {
        ProntuarioMedico prontuario = prontuarioRepositorio.findById(prontuarioId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
        prontuario.adicionarConsulta(consulta);
        prontuarioRepositorio.save(prontuario);
    }

    @Transactional
    public void vincularResultadoExame(Long prontuarioId, Long exameId, String resultado) {
        ProntuarioMedico prontuario = prontuarioRepositorio.findById(prontuarioId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
        
        Exame exame = prontuario.getExames().stream()
                .filter(e -> e.getId().equals(exameId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Exame não encontrado"));
        
        prontuario.vincularResultadoExame(exame, resultado);
        prontuarioRepositorio.save(prontuario);
    }

    public String gerarResumoHistorico(Long prontuarioId) {
        ProntuarioMedico prontuario = prontuarioRepositorio.findById(prontuarioId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
        return prontuario.gerarResumoHistorico();
    }

    public List<Consulta> buscarConsultasPorData(Long prontuarioId, LocalDate data) {
        ProntuarioMedico prontuario = prontuarioRepositorio.findById(prontuarioId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
        return prontuario.buscarConsultasPorData(data);
    }

    public List<Consulta> buscarConsultasPorProfissional(Long prontuarioId, ResponsavelSaude profissional) {
        ProntuarioMedico prontuario = prontuarioRepositorio.findById(prontuarioId)
                .orElseThrow(() -> new RuntimeException("Prontuário não encontrado"));
        return prontuario.buscarConsultasPorProfissional(profissional);
    }

    public ProntuarioMedico salvar(ProntuarioMedico prontuario) {
        return prontuarioRepositorio.save(prontuario);
    }

    public ProntuarioMedico getProntuarioByPaciente(Paciente paciente) {
        return prontuarioRepositorio.findByPaciente(paciente).orElse(null);
    }
}

