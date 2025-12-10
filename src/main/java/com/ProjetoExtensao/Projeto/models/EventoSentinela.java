package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "eventos_sentinelas")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class EventoSentinela {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tipoEvento; // Tipo de evento (ex: "Queda", "Diarreia", "Desnutrição", "Tentativa de Suicídio", etc.)

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    @Column(nullable = false)
    private LocalDate dataOcorrencia;

    @DateTimeFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataFim; // Para eventos que têm período

    @Column(columnDefinition = "TEXT")
    private String descricao; // Descrição detalhada do evento

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    public EventoSentinela(String tipoEvento, LocalDate dataOcorrencia, String descricao, Paciente paciente) {
        this.tipoEvento = tipoEvento;
        this.dataOcorrencia = dataOcorrencia;
        this.descricao = descricao;
        this.paciente = paciente;
    }
}

