package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "prescricoes")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Prescricao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String medicamento; // Nome do medicamento

    @Column(columnDefinition = "TEXT")
    private String dosagem; // Dosagem e posologia

    @Column(columnDefinition = "TEXT")
    private String instrucoes; // Instruções de uso

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(nullable = false)
    private LocalDate dataPrescricao;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataInicio;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataFim;

    @ManyToOne
    @JoinColumn(name = "prontuario_id", nullable = false)
    private ProntuarioMedico prontuarioMedico;

    @ManyToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta; // Consulta que gerou a prescrição

    public Prescricao(String medicamento, String dosagem, String instrucoes, LocalDate dataPrescricao, ProntuarioMedico prontuarioMedico) {
        this.medicamento = medicamento;
        this.dosagem = dosagem;
        this.instrucoes = instrucoes;
        this.dataPrescricao = dataPrescricao;
        this.prontuarioMedico = prontuarioMedico;
    }
}

