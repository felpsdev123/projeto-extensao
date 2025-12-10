package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.EventoSentinela;
import com.ProjetoExtensao.Projeto.models.Paciente;
import com.ProjetoExtensao.Projeto.repositorios.EventoSentinelaRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class EventoSentinelaService {
    private EventoSentinelaRepositorio eventoSentinelaRepositorio;
    private PacienteService pacienteService;

    public EventoSentinela registrarEvento(String pacienteCpf, String tipoEvento, LocalDate dataOcorrencia, 
                                           String descricao, LocalDate dataFim) {
        Paciente paciente = pacienteService.findPacienteByCpf(pacienteCpf);
        EventoSentinela evento = new EventoSentinela(tipoEvento, dataOcorrencia, descricao, paciente);
        if (dataFim != null) {
            evento.setDataFim(dataFim);
        }
        return eventoSentinelaRepositorio.save(evento);
    }

    public List<EventoSentinela> buscarEventosPorPaciente(Paciente paciente) {
        return eventoSentinelaRepositorio.findByPaciente(paciente);
    }

    public List<EventoSentinela> buscarEventosPorTipo(String tipoEvento) {
        return eventoSentinelaRepositorio.findByTipoEvento(tipoEvento);
    }

    public List<EventoSentinela> buscarEventosPorPeriodo(LocalDate inicio, LocalDate fim) {
        return eventoSentinelaRepositorio.findByDataOcorrenciaBetween(inicio, fim);
    }

    public long contarEventosPorTipo(String tipoEvento) {
        return eventoSentinelaRepositorio.countByTipoEvento(tipoEvento);
    }

    public double calcularPercentualIdosasComIncidentes() {
        long totalPacientes = pacienteService.findAllPacientes().size();
        if (totalPacientes == 0) return 0.0;
        
        long totalEventos = eventoSentinelaRepositorio.count();
        return (double) totalEventos / totalPacientes * 100.0;
    }

    public List<EventoSentinela> buscarTodosEventos() {
        return eventoSentinelaRepositorio.findAll();
    }

    public List<EventoSentinela> getEventosPorPaciente(Long pacienteId) {
        Paciente paciente = pacienteService.getPacienteById(pacienteId);
        if (paciente == null) {
            return List.of();
        }
        return eventoSentinelaRepositorio.findByPaciente(paciente);
    }

    public List<EventoSentinela> getAllEventos() {
        return eventoSentinelaRepositorio.findAll();
    }
}

