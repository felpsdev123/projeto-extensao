package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.DateTimeFormatter;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.models.Paciente;
import com.ProjetoExtensao.Projeto.models.ProntuarioMedico;
import com.ProjetoExtensao.Projeto.servicos.NavigationService;
import com.ProjetoExtensao.Projeto.servicos.PacienteService;
import com.ProjetoExtensao.Projeto.servicos.ProntuarioService;
import jakarta.annotation.PostConstruct;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;

@Component
@NoArgsConstructor
public class TelaProntuarios extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private PacienteService pacienteService;
    @Autowired
    private ProntuarioService prontuarioService;

    private JTextField campoCpf;
    private JTextArea areaResumo;
    private JPanel painelDetalhes;

    @PostConstruct
    private void initUI() {
        setTitle("Recanto do Sagrado Coração - Prontuários Médicos");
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
        JLabel titulo = new JLabel("Prontuários Médicos");
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(Cores.COR_LETRA_PAINEL);
        painelCentral.add(titulo, BorderLayout.NORTH);

        // Painel de pesquisa
        JPanel painelPesquisa = criarPainelPesquisa();
        painelCentral.add(painelPesquisa, BorderLayout.CENTER);

        // Painel de detalhes (inicialmente vazio)
        painelDetalhes = new JPanel();
        painelDetalhes.setLayout(new BoxLayout(painelDetalhes, BoxLayout.Y_AXIS));
        painelDetalhes.setBackground(Color.WHITE);
        painelDetalhes.setBorder(new EmptyBorder(20, 20, 20, 20));
        painelDetalhes.setVisible(false);

        JScrollPane scrollDetalhes = new JScrollPane(painelDetalhes);
        scrollDetalhes.setPreferredSize(new Dimension(0, 400));
        painelCentral.add(scrollDetalhes, BorderLayout.SOUTH);

        painelPrincipal.add(painelCentral, BorderLayout.CENTER);
        setContentPane(painelPrincipal);
    }

    private JPanel criarPainelPesquisa() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Buscar Prontuário"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Campo CPF
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel labelCpf = new JLabel("CPF do Paciente:");
        labelCpf.setFont(new Font("Arial", Font.BOLD, 14));
        painel.add(labelCpf, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        campoCpf = new JTextField(20);
        campoCpf.setFont(new Font("Arial", Font.PLAIN, 14));
        painel.add(campoCpf, gbc);

        // Botão buscar
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton btnBuscar = new JButton("Buscar");
        estilizarBotao(btnBuscar);
        btnBuscar.addActionListener(e -> buscarProntuario());
        painel.add(btnBuscar, gbc);

        // Painel de botões dos métodos
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JPanel painelBotoes = criarPainelBotoes();
        painel.add(painelBotoes, gbc);

        // Área de resumo
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        areaResumo = new JTextArea(15, 50);
        areaResumo.setFont(new Font("Arial", Font.PLAIN, 12));
        areaResumo.setEditable(false);
        areaResumo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollResumo = new JScrollPane(areaResumo);
        painel.add(scrollResumo, gbc);

        return painel;
    }

    private void buscarProntuario() {
        String cpf = campoCpf.getText().trim();
        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, informe o CPF do paciente.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Paciente paciente = pacienteService.findPacienteByCpf(cpf);
            ProntuarioMedico prontuario = prontuarioService.buscarPorPaciente(paciente);

            // Gerar resumo
            String resumo = prontuario.gerarResumoHistorico();
            areaResumo.setText(resumo);

            // Mostrar detalhes
            exibirDetalhesProntuario(prontuario);
            painelDetalhes.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar prontuário: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            areaResumo.setText("");
            painelDetalhes.setVisible(false);
        }
    }

    private void exibirDetalhesProntuario(ProntuarioMedico prontuario) {
        painelDetalhes.removeAll();

        try {
            // Consultas
            if (prontuario.getConsultas() != null && !prontuario.getConsultas().isEmpty()) {
                JLabel labelConsultas = new JLabel("Consultas:");
                labelConsultas.setFont(new Font("Arial", Font.BOLD, 16));
                painelDetalhes.add(labelConsultas);

                for (var consulta : prontuario.getConsultas()) {
                    String info = String.format("Data: %s | Hora: %s | Tipo: %s | Profissional: %s",
                            consulta.getData().format(DateTimeFormatter.DATE_TIME_FORMATTER),
                            consulta.getHora(),
                            consulta.getTipoConsulta(),
                            consulta.getResponsavelSaude().getNomeCompleto());
                    JLabel label = new JLabel(info);
                    painelDetalhes.add(label);
                }
                painelDetalhes.add(Box.createVerticalStrut(10));
            }

            // Prescrições
            if (prontuario.getPrescricoes() != null && !prontuario.getPrescricoes().isEmpty()) {
                JLabel labelPrescricoes = new JLabel("Prescrições:");
                labelPrescricoes.setFont(new Font("Arial", Font.BOLD, 16));
                painelDetalhes.add(labelPrescricoes);

                for (var prescricao : prontuario.getPrescricoes()) {
                    String info = String.format("Medicamento: %s | Dosagem: %s | Data: %s",
                            prescricao.getMedicamento(),
                            prescricao.getDosagem(),
                            prescricao.getDataPrescricao().format(DateTimeFormatter.DATE_TIME_FORMATTER));
                    JLabel label = new JLabel(info);
                    painelDetalhes.add(label);
                }
                painelDetalhes.add(Box.createVerticalStrut(10));
            }

            // Exames
            if (prontuario.getExames() != null && !prontuario.getExames().isEmpty()) {
                JLabel labelExames = new JLabel("Exames:");
                labelExames.setFont(new Font("Arial", Font.BOLD, 16));
                painelDetalhes.add(labelExames);

                for (var exame : prontuario.getExames()) {
                    String info = String.format("Tipo: %s | Status: %s | Data Solicitação: %s",
                            exame.getTipoExame(),
                            exame.getStatus(),
                            exame.getDataSolicitacao() != null ? exame.getDataSolicitacao().format(DateTimeFormatter.DATE_TIME_FORMATTER) : "N/A");
                    JLabel label = new JLabel(info);
                    painelDetalhes.add(label);
                }
                painelDetalhes.add(Box.createVerticalStrut(10));
            }

            // Vacinas
            if (prontuario.getHistoricoVacinacao() != null && !prontuario.getHistoricoVacinacao().isEmpty()) {
                JLabel labelVacinas = new JLabel("Histórico de Vacinação:");
                labelVacinas.setFont(new Font("Arial", Font.BOLD, 16));
                painelDetalhes.add(labelVacinas);

                for (var vacina : prontuario.getHistoricoVacinacao()) {
                    String info = String.format("Vacina: %s | Data: %s",
                            vacina.getIdentificacao(),
                            vacina.getDataAplicacao().format(DateTimeFormatter.DATE_TIME_FORMATTER));
                    JLabel label = new JLabel(info);
                    painelDetalhes.add(label);
                }
                painelDetalhes.add(Box.createVerticalStrut(10));
            }

            // Internações
            if (prontuario.getHistoricoInternacoes() != null && !prontuario.getHistoricoInternacoes().isEmpty()) {
                JLabel labelInternacoes = new JLabel("Histórico de Internações:");
                labelInternacoes.setFont(new Font("Arial", Font.BOLD, 16));
                painelDetalhes.add(labelInternacoes);

                for (String internacao : prontuario.getHistoricoInternacoes()) {
                    JLabel label = new JLabel(internacao);
                    painelDetalhes.add(label);
                }
            }
        } catch (Exception e) {
            JLabel erroLabel = new JLabel("Erro ao exibir detalhes: " + e.getMessage());
            erroLabel.setForeground(Color.RED);
            painelDetalhes.add(erroLabel);
        }

        painelDetalhes.revalidate();
        painelDetalhes.repaint();
    }

    private void estilizarBotao(JButton botao) {
        botao.setBackground(Cores.COR_RODAPE);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setFont(new Font("Arial", Font.BOLD, 14));
        botao.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        painel.setBackground(Color.WHITE);

        // Botão: Adicionar nova consulta
        JButton btnAdicionarConsulta = new JButton("+ Adicionar Consulta");
        estilizarBotao(btnAdicionarConsulta);
        btnAdicionarConsulta.addActionListener(e -> abrirDialogoAdicionarConsulta());
        painel.add(btnAdicionarConsulta);

        // Botão: Vincular resultado de exame
        JButton btnVincularExame = new JButton("✓ Vincular Resultado Exame");
        estilizarBotao(btnVincularExame);
        btnVincularExame.addActionListener(e -> abrirDialogoVincularExame());
        painel.add(btnVincularExame);

        // Botão: Gerar resumo do histórico
        JButton btnGerarResumo = new JButton("📋 Gerar Resumo");
        estilizarBotao(btnGerarResumo);
        btnGerarResumo.addActionListener(e -> gerarResumoRelatorio());
        painel.add(btnGerarResumo);

        // Botão: Buscar consultas por filtro
        JButton btnBuscaFiltrada = new JButton("🔍 Buscar por Data/Profissional");
        estilizarBotao(btnBuscaFiltrada);
        btnBuscaFiltrada.addActionListener(e -> abrirDialogoBuscaFiltrada());
        painel.add(btnBuscaFiltrada);

        return painel;
    }

    private void abrirDialogoAdicionarConsulta() {
        JOptionPane.showMessageDialog(this, "Funcionalidade de adicionar consulta será integrada com a tela de Consultas.", "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    private void abrirDialogoVincularExame() {
        JOptionPane.showMessageDialog(this, "Funcionalidade de vincular exame será integrada com a tela de Exames.", "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    private void gerarResumoRelatorio() {
        String cpf = campoCpf.getText().trim();
        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, busque um prontuário primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String resumo = areaResumo.getText();
        if (resumo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum prontuário carregado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Salvar resumo em arquivo de texto
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Prontuario_" + cpf + ".txt"));
        int resultado = fileChooser.showSaveDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File arquivo = fileChooser.getSelectedFile();
                java.io.FileWriter writer = new java.io.FileWriter(arquivo);
                writer.write(resumo);
                writer.close();
                JOptionPane.showMessageDialog(this, "Resumo salvo com sucesso em: " + arquivo.getAbsolutePath(), "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar arquivo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirDialogoBuscaFiltrada() {
        JDialog dialog = new JDialog(this, "Buscar Consultas por Filtro", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);

        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Filtro por Data
        gbc.gridx = 0;
        gbc.gridy = 0;
        painel.add(new JLabel("Data (dd/MM/yyyy):"), gbc);

        gbc.gridx = 1;
        JTextField campoData = new JTextField(20);
        painel.add(campoData, gbc);

        // Filtro por Profissional
        gbc.gridx = 0;
        gbc.gridy = 1;
        painel.add(new JLabel("Profissional:"), gbc);

        gbc.gridx = 1;
        JTextField campoProfissional = new JTextField(20);
        painel.add(campoProfissional, gbc);

        // Botão buscar
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton btnBuscar = new JButton("Buscar");
        estilizarBotao(btnBuscar);
        btnBuscar.addActionListener(e -> {
            String data = campoData.getText();
            String profissional = campoProfissional.getText();
            JOptionPane.showMessageDialog(dialog, "Busca por:\nData: " + data + "\nProfissional: " + profissional, "Resultados", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        painel.add(btnBuscar, gbc);

        dialog.add(painel);
        dialog.setVisible(true);
    }
}

