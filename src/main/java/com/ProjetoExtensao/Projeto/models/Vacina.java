package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "vacinas")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Vacina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(nullable = false)
    private LocalDate dataAplicacao;

    @Column(nullable = false)
    private String identificacao; // Nome da vacina (ex: "Influenza", "COVID-19", etc.)

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "prontuario_id")
    private ProntuarioMedico prontuarioMedico;

    public Vacina(LocalDate dataAplicacao, String identificacao, Paciente paciente) {
        this.dataAplicacao = dataAplicacao;
        this.identificacao = identificacao;
        this.paciente = paciente;
    }
}

