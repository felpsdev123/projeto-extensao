package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.DateTimeFormatter;
import com.ProjetoExtensao.Projeto.infra.IconManager;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.models.Consulta;
import com.ProjetoExtensao.Projeto.servicos.ConsultaService;
import com.ProjetoExtensao.Projeto.servicos.NavigationService;
import com.ProjetoExtensao.Projeto.servicos.PacienteService;
import jakarta.annotation.PostConstruct;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

@org.springframework.stereotype.Component
@NoArgsConstructor
public class TelaConsultas extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private ConsultaService consultaService;
    @Autowired
    private PacienteService pacienteService;

    private JTextField medicoDetalhesField;
    private JTextField consultaNumField;
    private JTextField dataConsultaField;
    private JTextField horaConsultaField;
    private JTextField pacienteDetalhesField;
    private JComboBox<String> tipoConsultaCombo;
    private JTextArea motivoConsultaArea;
    private JTextField diagnosticoField;
    private JTextArea anotacoesArea;

    // Campos de pesquisa
    private JTextField pacientCpfField;
    private JPanel pesquisaPanel;
    private JButton refreshButton;
    private JButton registrarDiagnosticoBtn;
    private JButton gerarEncaminhamentoBtn;


    @PostConstruct
    public void initUi() {
        setTitle("Recanto do Sagrado Coração - Consultas");
        setSize(1200, 800);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());

        Color azulEscuro = Cores.COR_RODAPE;
        Color cinzaTitulo = Cores.COR_LETRA_PAINEL;

        // CABEÇALHO INSTITUCIONAL
        JPanel headerPanel = panelsFactory.getHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        this.refreshButton = panelsFactory.getRefreshButton();

        // RODAPÉ
        JPanel footerPanel = panelsFactory.getFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);

        // PAINEL CENTRAL QUE CONTÉM O CONTEÚDO PRINCIPAL
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Cores.COR_FUNDO_CLARO);
        contentPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        add(contentPanel, BorderLayout.CENTER);

        // CABEÇALHO DE SEÇÃO "Consultas"
        JPanel sectionHeader = new JPanel(new BorderLayout(10, 0));
        sectionHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Cores.COR_LETRA_PAINEL));
        sectionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        sectionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sectionTitle = new JLabel("Consultas");
        sectionTitle.setFont(new Font("Arial", Font.PLAIN, 36));
        sectionTitle.setForeground(cinzaTitulo);
        sectionTitle.setBorder(new EmptyBorder(0, 20, 0, 0));
        sectionHeader.add(sectionTitle, BorderLayout.WEST);

        JPanel sectionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sectionButtonsPanel.setOpaque(false);

        JButton novaConsultaBtn = new JButton("Nova Consulta");
        novaConsultaBtn.setFont(new Font("Arial", Font.BOLD, 16));
        novaConsultaBtn.setBackground(azulEscuro);
        novaConsultaBtn.setForeground(Color.WHITE);
        novaConsultaBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        novaConsultaBtn.setFocusPainted(false);
        sectionButtonsPanel.add(novaConsultaBtn);

        // Ação do botão "Nova Consulta"
        novaConsultaBtn.addActionListener(e -> {
            navigationService.abrirTelaAgendamentoConsultas();
            dispose();
        });

        sectionHeader.add(sectionButtonsPanel, BorderLayout.EAST);
        contentPanel.add(sectionHeader);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // SEÇÃO "Parâmetros de Pesquisa"
        pesquisaPanel = new JPanel();
        pesquisaPanel.setLayout(new GridBagLayout());
        pesquisaPanel.setBackground(Cores.COR_FUNDO_CLARO);
        Border innerBorder = new EmptyBorder(20, 20, 20, 20);
        pesquisaPanel.setBorder(innerBorder);
        pesquisaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pesquisaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        // Painel para o título com fundo E3E0E0
        JPanel tituloPesquisaPanel = new JPanel(new BorderLayout());
        tituloPesquisaPanel.setBackground(Cores.COR_FUNDO_CLARO);
        tituloPesquisaPanel.setBorder(new EmptyBorder(0, 5, 0, 0));
        JLabel paramPesquisaLabel = new JLabel("Parâmetros de Pesquisa");
        paramPesquisaLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        paramPesquisaLabel.setForeground(new Color(0x556270));
        paramPesquisaLabel.setHorizontalAlignment(SwingConstants.LEFT);
        tituloPesquisaPanel.add(paramPesquisaLabel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        pesquisaPanel.add(tituloPesquisaPanel, gbc);

        gbc.gridwidth = 1;
        gbc.weightx = 0.5;

        JLabel pacientePesquisaLabel = new JLabel("Cpf do Paciente");
        pacientePesquisaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        pacientePesquisaLabel.setBackground(Cores.COR_FUNDO_CLARO);
        pacientePesquisaLabel.setForeground(azulEscuro);
        pesquisaPanel.add(pacientePesquisaLabel, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        pacientCpfField = new JTextField();
        pacientCpfField.setFont(new Font("Arial", Font.PLAIN, 16));
        pacientCpfField.setForeground(azulEscuro);
        addPlaceholder(pacientCpfField, "Cpf do paciente");
        pesquisaPanel.add(pacientCpfField, gbc);

        gbc.gridx = 2; // Coluna 3
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 0.0;
        JButton pesquisarBtn = new JButton("Pesquisar");
        pesquisarBtn.setFont(new Font("Arial", Font.BOLD, 14));
        pesquisarBtn.setBackground(azulEscuro);
        pesquisarBtn.setForeground(Color.WHITE);
        pesquisarBtn.setFocusPainted(false);
        pesquisarBtn.setBorder(new EmptyBorder(8, 15, 8, 15));
        pesquisaPanel.add(pesquisarBtn, gbc);

        contentPanel.add(pesquisaPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // SEÇÃO "Detalhes da Consulta"
        JPanel detalhesPanel = new JPanel();
        detalhesPanel.setLayout(new GridBagLayout());
        detalhesPanel.setBackground(Color.WHITE);
        detalhesPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        detalhesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detalhesTituloLabel = new JLabel("Detalhes da Consulta");
        detalhesTituloLabel.setFont(new Font("Arial", Font.BOLD, 18));
        detalhesTituloLabel.setForeground(azulEscuro);
        detalhesTituloLabel.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 15, 0);
        detalhesPanel.add(detalhesTituloLabel, gbc);

        Color borderColor = new Color(200, 200, 200);

        // Linha 1: Consulta, Data, Hora
        // Título Consulta
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.33;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        JLabel consultaLabel = new JLabel("Consulta:");
        consultaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        consultaLabel.setForeground(azulEscuro);
        detalhesPanel.add(consultaLabel, gbc);

        // Título Data da Consulta
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.33; // Coluna 2
        gbc.insets = new Insets(10, 10, 0, 0);
        JLabel dataConsultaLabel = new JLabel("Data da Consulta:");
        dataConsultaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dataConsultaLabel.setForeground(azulEscuro);
        detalhesPanel.add(dataConsultaLabel, gbc);

        // Título Hora da Consulta
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 0.34;
        gbc.insets = new Insets(10, 10, 0, 0);
        JLabel horaConsultaLabel = new JLabel("Hora da Consulta:");
        horaConsultaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        horaConsultaLabel.setForeground(azulEscuro);
        detalhesPanel.add(horaConsultaLabel, gbc);

        // Campos de texto para a Linha 1
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 2;
        consultaNumField = new JTextField();
        consultaNumField.setFont(new Font("Arial", Font.PLAIN, 16));
        consultaNumField.setBackground(Color.WHITE);
        consultaNumField.setEditable(false);
        consultaNumField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(consultaNumField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 10, 0);
        dataConsultaField = new JTextField();
        dataConsultaField.setFont(new Font("Arial", Font.PLAIN, 16));
        dataConsultaField.setBackground(Color.WHITE);
        dataConsultaField.setEditable(false);
        dataConsultaField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(dataConsultaField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(0, 10, 10, 0);
        horaConsultaField = new JTextField();
        horaConsultaField.setFont(new Font("Arial", Font.PLAIN, 16));
        horaConsultaField.setBackground(Color.WHITE);
        horaConsultaField.setEditable(false);
        horaConsultaField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(horaConsultaField, gbc);

        // Linha 2: Paciente
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        JLabel pacienteLabel = new JLabel("Paciente:");
        pacienteLabel.setFont(new Font("Arial", Font.BOLD, 14));
        pacienteLabel.setForeground(azulEscuro);
        detalhesPanel.add(pacienteLabel, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        pacienteDetalhesField = new JTextField();
        pacienteDetalhesField.setFont(new Font("Arial", Font.PLAIN, 16));
        pacienteDetalhesField.setBackground(Color.WHITE);
        pacienteDetalhesField.setEditable(false);
        pacienteDetalhesField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(pacienteDetalhesField, gbc);

        // Linha 3: Médico, Especialidade
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        JLabel medicoDetalhesLabel = new JLabel("Médico:");
        medicoDetalhesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        medicoDetalhesLabel.setForeground(azulEscuro);
        detalhesPanel.add(medicoDetalhesLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(10, 10, 0, 0);
        JLabel tipoConsultaLabel = new JLabel("Tipo de Consulta:");
        tipoConsultaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tipoConsultaLabel.setForeground(azulEscuro);
        detalhesPanel.add(tipoConsultaLabel, gbc);

        // Campos de texto para a Linha 3
        gbc.insets = new Insets(0, 0, 20, 0);

        gbc.gridx = 0;
        gbc.gridy = 6;
        medicoDetalhesField = new JTextField();
        medicoDetalhesField.setFont(new Font("Arial", Font.PLAIN, 16));
        medicoDetalhesField.setBackground(Color.WHITE);
        medicoDetalhesField.setEditable(false);
        medicoDetalhesField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(medicoDetalhesField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 10, 20, 0);
        tipoConsultaCombo = new JComboBox<>(new String[]{"Rotina", "Emergência", "Especializada"});
        tipoConsultaCombo.setFont(new Font("Arial", Font.PLAIN, 16));
        tipoConsultaCombo.setBackground(Color.WHITE);
        tipoConsultaCombo.setEditable(false);
        detalhesPanel.add(tipoConsultaCombo, gbc);

        // Linha 4: Motivo da Consulta
        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        JLabel motivoConsultaLabel = new JLabel("Motivo da Consulta:");
        motivoConsultaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        motivoConsultaLabel.setForeground(azulEscuro);
        detalhesPanel.add(motivoConsultaLabel, gbc);

        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 20, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weighty = 1.0;
        motivoConsultaArea = new JTextArea(8, 20);
        motivoConsultaArea.setFont(new Font("Arial", Font.PLAIN, 16));
        motivoConsultaArea.setBackground(Color.WHITE);
        motivoConsultaArea.setLineWrap(true);
        motivoConsultaArea.setWrapStyleWord(true);
        motivoConsultaArea.setEditable(false);
        motivoConsultaArea.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(motivoConsultaArea, gbc);

        // Linha 5: Diagnóstico (CID-10)
        gbc.gridy = 9;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel diagnosticoLabel = new JLabel("Diagnóstico (CID-10):");
        diagnosticoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        diagnosticoLabel.setForeground(azulEscuro);
        detalhesPanel.add(diagnosticoLabel, gbc);

        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 20, 0);
        diagnosticoField = new JTextField();
        diagnosticoField.setFont(new Font("Arial", Font.PLAIN, 16));
        diagnosticoField.setBackground(Color.WHITE);
        diagnosticoField.setEditable(false);
        diagnosticoField.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(diagnosticoField, gbc);

        // Linha 6: Anotações do Profissional
        gbc.gridy = 11;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel anotacoesLabel = new JLabel("Anotações do Profissional:");
        anotacoesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        anotacoesLabel.setForeground(azulEscuro);
        detalhesPanel.add(anotacoesLabel, gbc);

        gbc.gridy = 12;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 20, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weighty = 1.0;
        anotacoesArea = new JTextArea(10, 20);
        anotacoesArea.setFont(new Font("Arial", Font.PLAIN, 16));
        anotacoesArea.setBackground(Color.WHITE);
        anotacoesArea.setLineWrap(true);
        anotacoesArea.setWrapStyleWord(true);
        anotacoesArea.setEditable(false);
        anotacoesArea.setBorder(BorderFactory.createLineBorder(borderColor));
        detalhesPanel.add(anotacoesArea, gbc);

        // Linha 7: Botões de Ação
        gbc.gridy = 13;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 0, 0);
        JPanel botoesAcaoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        botoesAcaoPanel.setOpaque(false);
        
        registrarDiagnosticoBtn = new JButton("📋 Registrar Diagnóstico");
        registrarDiagnosticoBtn.setFont(new Font("Arial", Font.BOLD, 12));
        registrarDiagnosticoBtn.setBackground(new Color(0x4CAF50));
        registrarDiagnosticoBtn.setForeground(Color.WHITE);
        registrarDiagnosticoBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        registrarDiagnosticoBtn.setFocusPainted(false);
        registrarDiagnosticoBtn.addActionListener(e -> abrirDialogoRegistrarDiagnostico());
        botoesAcaoPanel.add(registrarDiagnosticoBtn);
        
        gerarEncaminhamentoBtn = new JButton("➜ Gerar Encaminhamento");
        gerarEncaminhamentoBtn.setFont(new Font("Arial", Font.BOLD, 12));
        gerarEncaminhamentoBtn.setBackground(new Color(0x2196F3));
        gerarEncaminhamentoBtn.setForeground(Color.WHITE);
        gerarEncaminhamentoBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        gerarEncaminhamentoBtn.setFocusPainted(false);
        gerarEncaminhamentoBtn.addActionListener(e -> abrirDialogoGerarEncaminhamento());
        botoesAcaoPanel.add(gerarEncaminhamentoBtn);
        
        detalhesPanel.add(botoesAcaoPanel, gbc);

        contentPanel.add(detalhesPanel);

        // Ação do botão Atualizar
        if (refreshButton != null) {
            refreshButton.addActionListener(e -> {
                limparCamposDetalhes();
                pacientCpfField.setText("");

                addPlaceholder(pacientCpfField, "Cpf do paciente");
                pesquisaPanel.setBackground(new Color(0xE3E0E0));
            });
        }

        // Ação do botão Pesquisar
        pesquisarBtn.addActionListener(e -> {
            String pacienteCpf = pacientCpfField.getText();

            Consulta consulta;

            if (!pacienteCpf.isEmpty()) {
                consulta = consultaService.findConsultaByPaciente(pacienteService.findPacienteByCpf(pacienteCpf));
            } else {
                consulta = null;
            }

            atualizarDadosConsulta(consulta);
        });
    }

    private void atualizarDadosConsulta(Consulta consulta) {
        if (consulta == null) {
            consultaNumField.setText("");
            dataConsultaField.setText("");
            horaConsultaField.setText("");
            tipoConsultaCombo.setSelectedIndex(0);
            motivoConsultaArea.setText("");
            diagnosticoField.setText("");
            anotacoesArea.setText("");
            JOptionPane.showMessageDialog(this, "Nenhuma consulta encontrada para este paciente.", "Informação", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try {
            consultaNumField.setText(consulta.getId().toString());
            dataConsultaField.setText(consulta.getData().format(DateTimeFormatter.DATE_TIME_FORMATTER));
            horaConsultaField.setText(consulta.getHora().toString());
            pacienteDetalhesField.setText(consulta.getPaciente().getNomeCompleto());
            medicoDetalhesField.setText(consulta.getResponsavelSaude().getNomeCompleto());
            
            // Tipo de Consulta
            if (consulta.getTipoConsulta() != null) {
                tipoConsultaCombo.setSelectedItem(consulta.getTipoConsulta().toString());
            } else {
                tipoConsultaCombo.setSelectedIndex(0);
            }
            
            // Motivo da Consulta
            motivoConsultaArea.setText(consulta.getMotivoConsulta() != null ? consulta.getMotivoConsulta() : "");
            
            // Diagnóstico
            diagnosticoField.setText(consulta.getDiagnosticoCID10() != null ? consulta.getDiagnosticoCID10() : "");
            
            // Anotações
            anotacoesArea.setText(consulta.getAnotacoesProfissional() != null ? consulta.getAnotacoesProfissional() : "");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao exibir detalhes da consulta: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para limpar os campos da seção Detalhes da Consulta
    private void limparCamposDetalhes() {
        consultaNumField.setText("");
        dataConsultaField.setText("");
        horaConsultaField.setText("");
        pacienteDetalhesField.setText("");
        medicoDetalhesField.setText("");
        tipoConsultaCombo.setSelectedIndex(0);
        motivoConsultaArea.setText("");
        diagnosticoField.setText("");
        anotacoesArea.setText("");

        // Garantir que a cor do texto seja azul escuro ao limpar os campos para futura digitação/carregamento
        if (consultaNumField != null) consultaNumField.setForeground(Cores.COR_RODAPE);
        if (dataConsultaField != null) dataConsultaField.setForeground(Cores.COR_RODAPE);
        if (horaConsultaField != null) horaConsultaField.setForeground(Cores.COR_RODAPE);
        if (pacienteDetalhesField != null) pacienteDetalhesField.setForeground(Cores.COR_RODAPE);
        if (medicoDetalhesField != null) medicoDetalhesField.setForeground(Cores.COR_RODAPE);
        if (motivoConsultaArea != null) motivoConsultaArea.setForeground(Cores.COR_RODAPE);
        if (diagnosticoField != null) diagnosticoField.setForeground(Cores.COR_RODAPE);
        if (anotacoesArea != null) anotacoesArea.setForeground(Cores.COR_RODAPE);

        if (pesquisaPanel != null) {
            pesquisaPanel.setBackground(Cores.COR_FUNDO_CLARO); // Volta para a cor original
        }
    }

    // Método para adicionar placeholder visual (mantido apenas para campos de pesquisa)
    private void addPlaceholder(JTextField textField, String placeholder) {
        Color placeholderColor = new Color(150, 150, 150);
        Color originalColor = Cores.COR_RODAPE;

        // Define o texto inicial e a cor
        textField.setText(placeholder);
        textField.setForeground(placeholderColor);

        // Adiciona o FocusListener
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(originalColor);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(placeholderColor);
                }
            }
        });
    }

    // Método para abrir diálogo de Registrar Diagnóstico
    private void abrirDialogoRegistrarDiagnostico() {
        if (consultaNumField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, busque uma consulta primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Registrar Diagnóstico", true);
        dialog.setSize(600, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        // CID-10
        JLabel cidLabel = new JLabel("Código CID-10:");
        cidLabel.setFont(new Font("Arial", Font.BOLD, 14));
        cidLabel.setForeground(Cores.COR_RODAPE);
        panel.add(cidLabel, gbc);

        gbc.gridy = 1;
        JTextField cidField = new JTextField(20);
        cidField.setFont(new Font("Arial", Font.PLAIN, 14));
        cidField.setText(diagnosticoField.getText());
        panel.add(cidField, gbc);

        // Anotações
        gbc.gridy = 2;
        JLabel anotacoesLabel = new JLabel("Anotações:");
        anotacoesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        anotacoesLabel.setForeground(Cores.COR_RODAPE);
        panel.add(anotacoesLabel, gbc);

        gbc.gridy = 3;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea anotacoesDialogArea = new JTextArea(10, 30);
        anotacoesDialogArea.setFont(new Font("Arial", Font.PLAIN, 14));
        anotacoesDialogArea.setLineWrap(true);
        anotacoesDialogArea.setWrapStyleWord(true);
        anotacoesDialogArea.setText(anotacoesArea.getText());
        anotacoesDialogArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        JScrollPane scrollPane = new JScrollPane(anotacoesDialogArea);
        panel.add(scrollPane, gbc);

        // Botões
        gbc.gridy = 4;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoesPanel.setOpaque(false);

        JButton salvarBtn = new JButton("Salvar");
        salvarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        salvarBtn.setBackground(new Color(0x4CAF50));
        salvarBtn.setForeground(Color.WHITE);
        salvarBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        salvarBtn.setFocusPainted(false);
        salvarBtn.addActionListener(e -> {
            diagnosticoField.setText(cidField.getText());
            anotacoesArea.setText(anotacoesDialogArea.getText());
            JOptionPane.showMessageDialog(dialog, "Diagnóstico registrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        botoesPanel.add(salvarBtn);

        JButton cancelarBtn = new JButton("Cancelar");
        cancelarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        cancelarBtn.setBackground(new Color(0xF44336));
        cancelarBtn.setForeground(Color.WHITE);
        cancelarBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        cancelarBtn.setFocusPainted(false);
        cancelarBtn.addActionListener(e -> dialog.dispose());
        botoesPanel.add(cancelarBtn);

        panel.add(botoesPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Método para abrir diálogo de Gerar Encaminhamento
    private void abrirDialogoGerarEncaminhamento() {
        if (consultaNumField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, busque uma consulta primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Gerar Encaminhamento", true);
        dialog.setSize(650, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        // Especialidade
        JLabel especialidadeLabel = new JLabel("Especialidade do Encaminhamento:");
        especialidadeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        especialidadeLabel.setForeground(Cores.COR_RODAPE);
        panel.add(especialidadeLabel, gbc);

        gbc.gridy = 1;
        JComboBox<String> especialidadeCombo = new JComboBox<>(new String[]{
            "Cardiologia", "Dermatologia", "Endocrinologia", "Gastroenterologia",
            "Neurologia", "Oftalmologia", "Ortopedia", "Pneumologia", "Psiquiatria", "Outra"
        });
        especialidadeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(especialidadeCombo, gbc);

        // Tipo de Exame
        gbc.gridy = 2;
        JLabel exameLabel = new JLabel("Tipo de Exame/Procedimento:");
        exameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        exameLabel.setForeground(Cores.COR_RODAPE);
        panel.add(exameLabel, gbc);

        gbc.gridy = 3;
        JComboBox<String> exameCombo = new JComboBox<>(new String[]{
            "Ressonância Magnética", "Tomografia", "Ultrassom", "Raio-X", "Eletrocardiograma",
            "Endoscopia", "Colonoscopia", "Eletroencefalograma", "Teste de Esforço", "Outro"
        });
        exameCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(exameCombo, gbc);

        // Justificativa
        gbc.gridy = 4;
        JLabel justificativaLabel = new JLabel("Justificativa Clínica:");
        justificativaLabel.setFont(new Font("Arial", Font.BOLD, 14));
        justificativaLabel.setForeground(Cores.COR_RODAPE);
        panel.add(justificativaLabel, gbc);

        gbc.gridy = 5;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea justificativaArea = new JTextArea(8, 30);
        justificativaArea.setFont(new Font("Arial", Font.PLAIN, 14));
        justificativaArea.setLineWrap(true);
        justificativaArea.setWrapStyleWord(true);
        justificativaArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        JScrollPane scrollPane = new JScrollPane(justificativaArea);
        panel.add(scrollPane, gbc);

        // Botões
        gbc.gridy = 6;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoesPanel.setOpaque(false);

        JButton gerarBtn = new JButton("Gerar Encaminhamento");
        gerarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        gerarBtn.setBackground(new Color(0x2196F3));
        gerarBtn.setForeground(Color.WHITE);
        gerarBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        gerarBtn.setFocusPainted(false);
        gerarBtn.addActionListener(e -> {
            String especialidade = (String) especialidadeCombo.getSelectedItem();
            String tipoExame = (String) exameCombo.getSelectedItem();
            String justificativa = justificativaArea.getText();

            if (justificativa.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Por favor, preencha a justificativa clínica.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Gerar relatório de encaminhamento
            String encaminhamento = String.format(
                "ENCAMINHAMENTO MÉDICO\n" +
                "════════════════════════════════════════\n" +
                "Paciente: %s\n" +
                "Médico: %s\n" +
                "Data: %s\n" +
                "════════════════════════════════════════\n" +
                "Especialidade Solicitada: %s\n" +
                "Tipo de Exame/Procedimento: %s\n\n" +
                "Justificativa Clínica:\n%s\n" +
                "════════════════════════════════════════",
                pacienteDetalhesField.getText(),
                medicoDetalhesField.getText(),
                dataConsultaField.getText(),
                especialidade,
                tipoExame,
                justificativa
            );

            // Salvar em arquivo
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File("Encaminhamento_" + pacienteDetalhesField.getText().replace(" ", "_") + ".txt"));
            int resultado = fileChooser.showSaveDialog(dialog);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                try {
                    java.nio.file.Files.write(
                        fileChooser.getSelectedFile().toPath(),
                        encaminhamento.getBytes()
                    );
                    JOptionPane.showMessageDialog(dialog, "Encaminhamento gerado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Erro ao salvar encaminhamento: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        botoesPanel.add(gerarBtn);

        JButton cancelarBtn = new JButton("Cancelar");
        cancelarBtn.setFont(new Font("Arial", Font.BOLD, 12));
        cancelarBtn.setBackground(new Color(0xF44336));
        cancelarBtn.setForeground(Color.WHITE);
        cancelarBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        cancelarBtn.setFocusPainted(false);
        cancelarBtn.addActionListener(e -> dialog.dispose());
        botoesPanel.add(cancelarBtn);

        panel.add(botoesPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}
