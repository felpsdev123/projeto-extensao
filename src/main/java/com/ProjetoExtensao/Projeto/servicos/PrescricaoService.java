package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.Consulta;
import com.ProjetoExtensao.Projeto.models.Prescricao;
import com.ProjetoExtensao.Projeto.models.ProntuarioMedico;
import com.ProjetoExtensao.Projeto.repositorios.PrescricaoRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class PrescricaoService {
    private PrescricaoRepositorio prescricaoRepositorio;
    private ProntuarioService prontuarioService;

    public Prescricao criarPrescricao(Long prontuarioId, String medicamento, String dosagem, 
                                     String instrucoes, LocalDate dataPrescricao, Consulta consulta) {
        ProntuarioMedico prontuario = prontuarioService.buscarPorPacienteId(prontuarioId);
        Prescricao prescricao = new Prescricao(medicamento, dosagem, instrucoes, dataPrescricao, prontuario);
        prescricao.setConsulta(consulta);
        return prescricaoRepositorio.save(prescricao);
    }

    public List<Prescricao> buscarPrescricoesPorProntuario(ProntuarioMedico prontuario) {
        return prescricaoRepositorio.findByProntuarioMedico(prontuario);
    }

    public List<Prescricao> buscarMedicamentosAtivos(Long prontuarioId) {
        ProntuarioMedico prontuario = prontuarioService.buscarPorPacienteId(prontuarioId);
        List<Prescricao> todas = prescricaoRepositorio.findByProntuarioMedico(prontuario);
        LocalDate hoje = LocalDate.now();
        return todas.stream()
                .filter(p -> p.getDataFim() == null || p.getDataFim().isAfter(hoje))
                .toList();
    }

    public List<Prescricao> buscarPrescricoesPorPeriodo(LocalDate inicio, LocalDate fim) {
        return prescricaoRepositorio.findByDataPrescricaoBetween(inicio, fim);
    }
}

