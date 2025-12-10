package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.DateTimeFormatter;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.models.Paciente;
import com.ProjetoExtensao.Projeto.models.Prescricao;
import com.ProjetoExtensao.Projeto.models.ProntuarioMedico;
import com.ProjetoExtensao.Projeto.models.Vacina;
import com.ProjetoExtensao.Projeto.servicos.*;
import jakarta.annotation.PostConstruct;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Component
@NoArgsConstructor
public class TelaRelatorios extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private PacienteService pacienteService;
    @Autowired
    private ProntuarioService prontuarioService;
    @Autowired
    private VacinaService vacinaService;
    @Autowired
    private PrescricaoService prescricaoService;
    @Autowired
    private EventoSentinelaService eventoSentinelaService;

    private JTextField campoCpfRelatorio;
    private JTextField campoVacinaPercentual;
    private JTextArea areaRelatorio;
    private JPanel painelRelatorios;

    @PostConstruct
    private void initUI() {
        setTitle("Recanto do Sagrado Coração - Relatórios");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.setBackground(Cores.COR_FUNDO_CLARO);

        // Header e Footer
        painelPrincipal.add(panelsFactory.getHeaderPanel(), BorderLayout.NORTH);
        painelPrincipal.add(panelsFactory.getFooterPanel(), BorderLayout.SOUTH);

        // Painel central
        JPanel painelCentral = new JPanel(new BorderLayout(20, 20));
        painelCentral.setBackground(Cores.COR_FUNDO_CLARO);
        painelCentral.setBorder(new EmptyBorder(20, 40, 20, 40));

        // Título
        JLabel titulo = new JLabel("Relatórios");
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(Cores.COR_LETRA_PAINEL);
        painelCentral.add(titulo, BorderLayout.NORTH);

        // Painel de controles
        JPanel painelControles = criarPainelControles();
        painelCentral.add(painelControles, BorderLayout.WEST);

        // Painel de relatórios
        painelRelatorios = new JPanel(new BorderLayout());
        painelRelatorios.setBackground(Color.WHITE);
        painelRelatorios.setBorder(new TitledBorder("Resultado dos Relatórios"));
        
        areaRelatorio = new JTextArea(20, 50);
        areaRelatorio.setFont(new Font("Arial", Font.PLAIN, 12));
        areaRelatorio.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaRelatorio);
        painelRelatorios.add(scroll, BorderLayout.CENTER);
        
        painelCentral.add(painelRelatorios, BorderLayout.CENTER);

        painelPrincipal.add(painelCentral, BorderLayout.CENTER);
        setContentPane(painelPrincipal);
    }

    private JPanel criarPainelControles() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Gerar Relatórios"));
        painel.setPreferredSize(new Dimension(350, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Relatório de Idosa Específica
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel labelTitulo1 = new JLabel("1. Relatório de Idosa Específica");
        labelTitulo1.setFont(new Font("Arial", Font.BOLD, 14));
        painel.add(labelTitulo1, gbc);

        gbc.gridy = 1;
        JLabel labelCpf = new JLabel("CPF da Idosa:");
        painel.add(labelCpf, gbc);

        gbc.gridy = 2;
        campoCpfRelatorio = new JTextField(20);
        painel.add(campoCpfRelatorio, gbc);

        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnRelatorioIdosa = new JButton("Gerar Relatório");
        estilizarBotao(btnRelatorioIdosa);
        btnRelatorioIdosa.addActionListener(e -> gerarRelatorioIdosa());
        painel.add(btnRelatorioIdosa, gbc);

        // Separador
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        JSeparator separador1 = new JSeparator();
        painel.add(separador1, gbc);

        // Percentual de Vacinação
        gbc.gridy = 5;
        JLabel labelTitulo2 = new JLabel("2. Percentual de Vacinação");
        labelTitulo2.setFont(new Font("Arial", Font.BOLD, 14));
        painel.add(labelTitulo2, gbc);

        gbc.gridy = 6;
        JLabel labelVacina = new JLabel("Identificação da Vacina:");
        painel.add(labelVacina, gbc);

        gbc.gridy = 7;
        campoVacinaPercentual = new JTextField(20);
        painel.add(campoVacinaPercentual, gbc);

        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnPercentualVacina = new JButton("Calcular Percentual");
        estilizarBotao(btnPercentualVacina);
        btnPercentualVacina.addActionListener(e -> calcularPercentualVacina());
        painel.add(btnPercentualVacina, gbc);

        // Separador
        gbc.gridy = 9;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        JSeparator separador2 = new JSeparator();
        painel.add(separador2, gbc);

        // Percentual de Incidentes
        gbc.gridy = 10;
        JLabel labelTitulo3 = new JLabel("3. Percentual de Incidentes");
        labelTitulo3.setFont(new Font("Arial", Font.BOLD, 14));
        painel.add(labelTitulo3, gbc);

        gbc.gridy = 11;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnPercentualIncidentes = new JButton("Calcular Percentual");
        estilizarBotao(btnPercentualIncidentes);
        btnPercentualIncidentes.addActionListener(e -> calcularPercentualIncidentes());
        painel.add(btnPercentualIncidentes, gbc);

        return painel;
    }

    private void gerarRelatorioIdosa() {
        String cpf = campoCpfRelatorio.getText().trim();
        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, informe o CPF da idosa.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Paciente paciente = pacienteService.findPacienteByCpf(cpf);
            ProntuarioMedico prontuario = prontuarioService.buscarPorPaciente(paciente);

            StringBuilder relatorio = new StringBuilder();
            relatorio.append("=== RELATÓRIO DE IDOSA ESPECÍFICA ===\n\n");

            // Dados pessoais
            relatorio.append("DADOS PESSOAIS:\n");
            relatorio.append("Nome: ").append(paciente.getNomeCompleto()).append("\n");
            relatorio.append("CPF: ").append(paciente.getCpf()).append("\n");
            relatorio.append("Cartão SUS: ").append(paciente.getCartaoSUS()).append("\n");
            
            // Calcular idade
            Period periodo = Period.between(paciente.getDataNascimento(), LocalDate.now());
            int idade = periodo.getYears();
            relatorio.append("Idade: ").append(idade).append(" anos\n");
            relatorio.append("Data de Nascimento: ").append(paciente.getDataNascimento().format(DateTimeFormatter.DATE_TIME_FORMATTER)).append("\n");
            relatorio.append("Data de Entrada: ").append(paciente.getDataEntrada().format(DateTimeFormatter.DATE_TIME_FORMATTER)).append("\n");
            relatorio.append("Nome da Mãe: ").append(paciente.getNomeMae() != null ? paciente.getNomeMae() : "Não informado").append("\n\n");

            // Medicamentos ativos
            relatorio.append("MEDICAMENTOS ATIVOS:\n");
            List<Prescricao> medicamentosAtivos = prescricaoService.buscarMedicamentosAtivos(prontuario.getId());
            if (medicamentosAtivos.isEmpty()) {
                relatorio.append("Nenhum medicamento ativo no momento.\n\n");
            } else {
                for (Prescricao prescricao : medicamentosAtivos) {
                    relatorio.append("- ").append(prescricao.getMedicamento());
                    if (prescricao.getDosagem() != null && !prescricao.getDosagem().isEmpty()) {
                        relatorio.append(" (").append(prescricao.getDosagem()).append(")");
                    }
                    relatorio.append("\n");
                    if (prescricao.getInstrucoes() != null && !prescricao.getInstrucoes().isEmpty()) {
                        relatorio.append("  Instruções: ").append(prescricao.getInstrucoes()).append("\n");
                    }
                }
                relatorio.append("\n");
            }

            // Vacinas
            relatorio.append("VACINAS JÁ TOMADAS:\n");
            List<Vacina> vacinas = vacinaService.buscarVacinasPorPaciente(paciente);
            if (vacinas.isEmpty()) {
                relatorio.append("Nenhuma vacina registrada.\n\n");
            } else {
                for (Vacina vacina : vacinas) {
                    relatorio.append("- ").append(vacina.getIdentificacao())
                            .append(" - Data: ").append(vacina.getDataAplicacao().format(DateTimeFormatter.DATE_TIME_FORMATTER))
                            .append("\n");
                }
                relatorio.append("\n");
            }

            // Resumo do prontuário
            relatorio.append("RESUMO DO PRONTUÁRIO:\n");
            relatorio.append(prontuario.gerarResumoHistorico());

            areaRelatorio.setText(relatorio.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            areaRelatorio.setText("");
        }
    }

    private void calcularPercentualVacina() {
        String identificacao = campoVacinaPercentual.getText().trim();
        if (identificacao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, informe a identificação da vacina.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double percentual = vacinaService.calcularPercentualVacinacao(identificacao);
            long totalPacientes = pacienteService.findAllPacientes().size();
            long totalVacinados = vacinaService.contarVacinasPorIdentificacao(identificacao);

            StringBuilder resultado = new StringBuilder();
            resultado.append("=== PERCENTUAL DE VACINAÇÃO ===\n\n");
            resultado.append("Vacina: ").append(identificacao).append("\n");
            resultado.append("Total de Pacientes: ").append(totalPacientes).append("\n");
            resultado.append("Total Vacinados: ").append(totalVacinados).append("\n");
            resultado.append("Percentual: ").append(String.format("%.2f", percentual)).append("%\n");

            areaRelatorio.setText(resultado.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao calcular percentual: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            areaRelatorio.setText("");
        }
    }

    private void calcularPercentualIncidentes() {
        try {
            double percentual = eventoSentinelaService.calcularPercentualIdosasComIncidentes();
            long totalPacientes = pacienteService.findAllPacientes().size();
            long totalEventos = eventoSentinelaService.buscarTodosEventos().size();

            StringBuilder resultado = new StringBuilder();
            resultado.append("=== PERCENTUAL DE IDOSAS COM INCIDENTES ===\n\n");
            resultado.append("Total de Pacientes: ").append(totalPacientes).append("\n");
            resultado.append("Total de Eventos Sentinelas: ").append(totalEventos).append("\n");
            resultado.append("Percentual: ").append(String.format("%.2f", percentual)).append("%\n\n");

            // Detalhamento por tipo
            resultado.append("DETALHAMENTO POR TIPO DE EVENTO:\n");
            String[] tipos = {"Queda", "Diarreia", "Desnutrição", "Tentativa de Suicídio", "Agravos Institucionais"};
            for (String tipo : tipos) {
                long count = eventoSentinelaService.contarEventosPorTipo(tipo);
                if (count > 0) {
                    resultado.append("- ").append(tipo).append(": ").append(count).append(" ocorrência(s)\n");
                }
            }

            areaRelatorio.setText(resultado.toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao calcular percentual: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            areaRelatorio.setText("");
        }
    }

    private void estilizarBotao(JButton botao) {
        botao.setBackground(Cores.COR_RODAPE);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setFont(new Font("Arial", Font.BOLD, 14));
        botao.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}

