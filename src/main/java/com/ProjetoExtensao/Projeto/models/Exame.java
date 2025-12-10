package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "exames")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Exame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tipoExame; // Tipo de exame (ex: "Hemograma", "Raio-X", etc.)

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataSolicitacao;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataResultado;

    @Column(columnDefinition = "TEXT")
    private String resultado; // Resultado do exame

    @Column(nullable = false)
    private String status; // "SOLICITADO", "REALIZADO", "CANCELADO"

    @ManyToOne
    @JoinColumn(name = "prontuario_id", nullable = false)
    private ProntuarioMedico prontuarioMedico;

    @ManyToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta; // Consulta que solicitou o exame

    public Exame(String tipoExame, LocalDate dataSolicitacao, String status, ProntuarioMedico prontuarioMedico) {
        this.tipoExame = tipoExame;
        this.dataSolicitacao = dataSolicitacao;
        this.status = status;
        this.prontuarioMedico = prontuarioMedico;
    }
}

