package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.Paciente;
import com.ProjetoExtensao.Projeto.models.Vacina;
import com.ProjetoExtensao.Projeto.repositorios.VacinaRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class VacinaService {
    private VacinaRepositorio vacinaRepositorio;
    private PacienteService pacienteService;

    public Vacina salvarVacina(String pacienteCpf, LocalDate dataAplicacao, String identificacao) {
        Paciente paciente = pacienteService.findPacienteByCpf(pacienteCpf);
        Vacina vacina = new Vacina(dataAplicacao, identificacao, paciente);
        return vacinaRepositorio.save(vacina);
    }

    public List<Vacina> buscarVacinasPorPaciente(Paciente paciente) {
        return vacinaRepositorio.findByPaciente(paciente);
    }

    public List<Vacina> buscarVacinasPorIdentificacao(String identificacao) {
        return vacinaRepositorio.findByIdentificacao(identificacao);
    }

    public long contarVacinasPorIdentificacao(String identificacao) {
        return vacinaRepositorio.countByIdentificacao(identificacao);
    }

    public List<Vacina> buscarTodasVacinas() {
        return vacinaRepositorio.findAll();
    }

    public double calcularPercentualVacinacao(String identificacaoVacina) {
        long totalPacientes = pacienteService.findAllPacientes().size();
        if (totalPacientes == 0) return 0.0;
        
        long totalVacinados = contarVacinasPorIdentificacao(identificacaoVacina);
        return (double) totalVacinados / totalPacientes * 100.0;
    }

    public List<Vacina> getVacinasPorPaciente(Long pacienteId) {
        Paciente paciente = pacienteService.getPacienteById(pacienteId);
        if (paciente == null) {
            return List.of();
        }
        return vacinaRepositorio.findByPaciente(paciente);
    }

    public List<Vacina> getAllVacinas() {
        return vacinaRepositorio.findAll();
    }
}

