package com.ProjetoExtensao.Projeto.repositorios;

import com.ProjetoExtensao.Projeto.models.EventoSentinela;
import com.ProjetoExtensao.Projeto.models.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EventoSentinelaRepositorio extends JpaRepository<EventoSentinela, Long> {
    List<EventoSentinela> findByPaciente(Paciente paciente);
    List<EventoSentinela> findByTipoEvento(String tipoEvento);
    List<EventoSentinela> findByDataOcorrenciaBetween(LocalDate inicio, LocalDate fim);
    long countByTipoEvento(String tipoEvento);
}

