package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.*;
import com.ProjetoExtensao.Projeto.repositorios.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RelatorioService {
    private final PacienteService pacienteService;
    private final ProntuarioService prontuarioService;
    private final VacinaService vacinaService;
    private final EventoSentinelaService eventoSentinelaService;
    private final PrescricaoService prescricaoService;

    /**
     * Gera relatório completo de uma idosa específica
     */
    public String gerarRelatorioPaciente(Long pacienteId) {
        Paciente paciente = pacienteService.getPacienteById(pacienteId);
        if (paciente == null) {
            return "Paciente não encontrado";
        }

        ProntuarioMedico prontuario = prontuarioService.getProntuarioByPaciente(paciente);
        StringBuilder relatorio = new StringBuilder();

        relatorio.append("========================================\n");
        relatorio.append("RELATÓRIO COMPLETO DA IDOSA\n");
        relatorio.append("========================================\n\n");

        // Dados pessoais
        relatorio.append("1. DADOS PESSOAIS\n");
        relatorio.append("─────────────────\n");
        relatorio.append("Nome: ").append(paciente.getNomeCompleto()).append("\n");
        relatorio.append("CPF: ").append(paciente.getCpf()).append("\n");
        relatorio.append("Cartão SUS: ").append(paciente.getCartaoSUS()).append("\n");
        relatorio.append("Data de Nascimento: ").append(paciente.getDataNascimento()).append("\n");
        relatorio.append("Idade: ").append(calcularIdade(paciente.getDataNascimento())).append(" anos\n");
        relatorio.append("Nome da Mãe: ").append(paciente.getNomeMae()).append("\n");
        relatorio.append("Data de Entrada: ").append(paciente.getDataEntrada()).append("\n\n");

        // Medicamentos (Prescrições)
        relatorio.append("2. MEDICAMENTOS EM USO\n");
        relatorio.append("──────────────────────\n");
        if (prontuario != null && !prontuario.getPrescricoes().isEmpty()) {
            prontuario.getPrescricoes().forEach(presc -> {
                relatorio.append("• ").append(presc.getMedicamento())
                        .append(" - ").append(presc.getDosagem())
                        .append(" - Instruções: ").append(presc.getInstrucoes()).append("\n");
            });
        } else {
            relatorio.append("Nenhum medicamento registrado\n");
        }
        relatorio.append("\n");

        // Histórico de Vacinação
        relatorio.append("3. HISTÓRICO DE VACINAÇÃO\n");
        relatorio.append("────────────────────────\n");
        List<Vacina> vacinas = vacinaService.getVacinasPorPaciente(pacienteId);
        if (!vacinas.isEmpty()) {
            vacinas.forEach(v -> {
                relatorio.append("• ").append(v.getIdentificacao())
                        .append(" - Data: ").append(v.getDataAplicacao()).append("\n");
            });
        } else {
            relatorio.append("Nenhuma vacina registrada\n");
        }
        relatorio.append("\n");

        // Eventos Sentinelas/Agravos
        relatorio.append("4. EVENTOS SENTINELAS E AGRAVOS INSTITUCIONAIS\n");
        relatorio.append("──────────────────────────────────────────────\n");
        List<EventoSentinela> eventos = eventoSentinelaService.getEventosPorPaciente(pacienteId);
        if (!eventos.isEmpty()) {
            eventos.forEach(e -> {
                relatorio.append("• ").append(e.getTipoEvento())
                        .append(" - Data: ").append(e.getDataOcorrencia());
                if (e.getDataFim() != null) {
                    relatorio.append(" a ").append(e.getDataFim());
                }
                relatorio.append("\n  Descrição: ").append(e.getDescricao()).append("\n");
            });
        } else {
            relatorio.append("Nenhum evento registrado\n");
        }
        relatorio.append("\n");

        return relatorio.toString();
    }

    /**
     * Calcula o percentual de vacinação para uma vacina específica
     */
    public double calcularPercentualVacinacao(String nomeVacina, LocalDate dataInicio, LocalDate dataFim) {
        List<Paciente> todosPacientes = pacienteService.getAllPacientes();
        long vacinadosComVacina = todosPacientes.stream()
                .flatMap(p -> vacinaService.getVacinasPorPaciente(p.getId()).stream())
                .filter(v -> v.getIdentificacao().equalsIgnoreCase(nomeVacina))
                .filter(v -> !v.getDataAplicacao().isBefore(dataInicio) && !v.getDataAplicacao().isAfter(dataFim))
                .count();

        if (todosPacientes.isEmpty()) {
            return 0;
        }

        return (vacinadosComVacina * 100.0) / todosPacientes.size();
    }

    /**
     * Calcula o percentual de idosas que tiveram eventos sentinelas/agravos
     */
    public Map<String, Double> calcularPercentualEventosSentinelas(LocalDate dataInicio, LocalDate dataFim) {
        List<Paciente> todosPacientes = pacienteService.getAllPacientes();
        List<EventoSentinela> todosEventos = eventoSentinelaService.getAllEventos();

        Map<String, Long> contagemEventos = todosEventos.stream()
                .filter(e -> !e.getDataOcorrencia().isBefore(dataInicio) && !e.getDataOcorrencia().isAfter(dataFim))
                .collect(Collectors.groupingBy(EventoSentinela::getTipoEvento, Collectors.counting()));

        return contagemEventos.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> (e.getValue() * 100.0) / todosPacientes.size()
                ));
    }

    /**
     * Gera relatório consolidado por período
     */
    public String gerarRelatorioPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        StringBuilder relatorio = new StringBuilder();

        relatorio.append("========================================\n");
        relatorio.append("RELATÓRIO CONSOLIDADO DO PERÍODO\n");
        relatorio.append("De: ").append(dataInicio).append(" a ").append(dataFim).append("\n");
        relatorio.append("========================================\n\n");

        // Total de idosas
        List<Paciente> todosPacientes = pacienteService.getAllPacientes();
        relatorio.append("Total de Idosas Registradas: ").append(todosPacientes.size()).append("\n\n");

        // Vacinação
        relatorio.append("COBERTURA VACINAL\n");
        relatorio.append("─────────────────\n");
        List<String> tiposVacinas = vacinaService.getAllVacinas().stream()
                .map(Vacina::getIdentificacao)
                .distinct()
                .toList();

        for (String vacina : tiposVacinas) {
            double percentual = calcularPercentualVacinacao(vacina, dataInicio, dataFim);
            relatorio.append(String.format("• %s: %.2f%%\n", vacina, percentual));
        }
        relatorio.append("\n");

        // Eventos Sentinelas
        relatorio.append("INCIDÊNCIA DE EVENTOS SENTINELAS E AGRAVOS\n");
        relatorio.append("──────────────────────────────────────────\n");
        Map<String, Double> percentuaisEventos = calcularPercentualEventosSentinelas(dataInicio, dataFim);

        if (percentuaisEventos.isEmpty()) {
            relatorio.append("Nenhum evento registrado no período\n");
        } else {
            percentuaisEventos.forEach((tipo, percentual) -> {
                relatorio.append(String.format("• %s: %.2f%% das idosas\n", tipo, percentual));
            });
        }

        return relatorio.toString();
    }

    /**
     * Método auxiliar para calcular idade
     */
    private int calcularIdade(LocalDate dataNascimento) {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }
}
