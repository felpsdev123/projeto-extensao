package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "consultas")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Consulta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate data;

    @Column(nullable = false, columnDefinition = "TIME")
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    private TipoConsulta tipoConsulta;

    @ManyToOne
    @JoinColumn(name = "responsavel_id", nullable = false)
    private ResponsavelSaude responsavelSaude;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @Column(columnDefinition = "TEXT")
    private String motivoConsulta; // Motivo da consulta

    @Column(length = 10)
    private String diagnosticoCID10; // Código CID-10 do diagnóstico

    @Column(columnDefinition = "TEXT")
    private String anotacoesProfissional; // Anotações do profissional

    @ManyToOne
    @JoinColumn(name = "prontuario_id")
    private ProntuarioMedico prontuarioMedico;

    public Consulta(LocalDate data, LocalTime hora, String tipoConsulta, ResponsavelSaude responsavelSaude, Paciente paciente) {
        this.data = data;
        this.hora = hora;
        this.tipoConsulta = TipoConsulta.getType(tipoConsulta);
        this.responsavelSaude = responsavelSaude;
        this.paciente = paciente;
    }

    // Método para registrar diagnóstico
    public void registrarDiagnostico(String diagnosticoCID10, String anotacoes) {
        this.diagnosticoCID10 = diagnosticoCID10;
        this.anotacoesProfissional = anotacoes;
    }

    // Método para gerar encaminhamento para exame/especialista
    public String gerarEncaminhamento(String especialidade, String tipoExame) {
        StringBuilder encaminhamento = new StringBuilder();
        encaminhamento.append("=== ENCAMINHAMENTO MÉDICO ===\n");
        encaminhamento.append("Paciente: ").append(paciente.getNomeCompleto()).append("\n");
        encaminhamento.append("Data da Consulta: ").append(data).append("\n");
        encaminhamento.append("Profissional: ").append(responsavelSaude.getNomeCompleto()).append("\n");
        encaminhamento.append("Diagnóstico CID-10: ").append(diagnosticoCID10).append("\n");
        encaminhamento.append("Especialidade Solicitada: ").append(especialidade).append("\n");
        encaminhamento.append("Tipo de Exame: ").append(tipoExame).append("\n");
        encaminhamento.append("Motivo: ").append(motivoConsulta).append("\n");
        encaminhamento.append("Anotações: ").append(anotacoesProfissional).append("\n");
        return encaminhamento.toString();
    }
}
