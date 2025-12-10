package com.ProjetoExtensao.Projeto.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prontuarios_medicos")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class ProntuarioMedico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "paciente_id", nullable = false, unique = true)
    private Paciente paciente;

    @OneToMany(mappedBy = "prontuarioMedico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Consulta> consultas = new ArrayList<>();

    @OneToMany(mappedBy = "prontuarioMedico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Prescricao> prescricoes = new ArrayList<>();

    @OneToMany(mappedBy = "prontuarioMedico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Exame> exames = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "historico_internacoes", joinColumns = @JoinColumn(name = "prontuario_id"))
    @Column(name = "internacao", columnDefinition = "TEXT")
    private List<String> historicoInternacoes = new ArrayList<>();

    @OneToMany(mappedBy = "prontuarioMedico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Vacina> historicoVacinacao = new ArrayList<>();

    public ProntuarioMedico(Paciente paciente) {
        this.paciente = paciente;
    }

    // Métodos solicitados
    public void adicionarConsulta(Consulta consulta) {
        consultas.add(consulta);
        consulta.setProntuarioMedico(this);
    }

    public void vincularResultadoExame(Exame exame, String resultado) {
        exame.setResultado(resultado);
        exame.setStatus("REALIZADO");
        if (!exames.contains(exame)) {
            exames.add(exame);
            exame.setProntuarioMedico(this);
        }
    }

    public String gerarResumoHistorico() {
        StringBuilder resumo = new StringBuilder();
        resumo.append("=== RESUMO DO PRONTUÁRIO ===\n\n");
        resumo.append("Paciente: ").append(paciente.getNomeCompleto()).append("\n");
        resumo.append("CPF: ").append(paciente.getCpf()).append("\n");
        resumo.append("Cartão SUS: ").append(paciente.getCartaoSUS()).append("\n\n");
        
        resumo.append("Total de Consultas: ").append(consultas.size()).append("\n");
        resumo.append("Total de Prescrições: ").append(prescricoes.size()).append("\n");
        resumo.append("Total de Exames: ").append(exames.size()).append("\n");
        resumo.append("Total de Vacinas: ").append(historicoVacinacao.size()).append("\n");
        resumo.append("Internações: ").append(historicoInternacoes.size()).append("\n");
        
        return resumo.toString();
    }

    public List<Consulta> buscarConsultasPorData(java.time.LocalDate data) {
        return consultas.stream()
                .filter(c -> c.getData().equals(data))
                .toList();
    }

    public List<Consulta> buscarConsultasPorProfissional(ResponsavelSaude profissional) {
        return consultas.stream()
                .filter(c -> c.getResponsavelSaude().equals(profissional))
                .toList();
    }
}

