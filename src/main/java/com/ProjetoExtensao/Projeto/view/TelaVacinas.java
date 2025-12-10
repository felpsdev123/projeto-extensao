package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.DateTimeFormatter;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.models.Vacina;
import com.ProjetoExtensao.Projeto.servicos.NavigationService;
import com.ProjetoExtensao.Projeto.servicos.PacienteService;
import com.ProjetoExtensao.Projeto.servicos.VacinaService;
import jakarta.annotation.PostConstruct;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

@Component
@NoArgsConstructor
public class TelaVacinas extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private VacinaService vacinaService;
    @Autowired
    private PacienteService pacienteService;

    private JTextField campoCpf;
    private JTextField campoData;
    private JTextField campoIdentificacao;
    private JTable tabelaVacinas;
    private DefaultTableModel modeloTabela;

    @PostConstruct
    private void initUI() {
        setTitle("Recanto do Sagrado Coração - Controle de Vacinas");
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
        JLabel titulo = new JLabel("Controle de Vacinas");
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(Cores.COR_LETRA_PAINEL);
        painelCentral.add(titulo, BorderLayout.NORTH);

        // Painel de cadastro
        JPanel painelCadastro = criarPainelCadastro();
        painelCentral.add(painelCadastro, BorderLayout.WEST);

        // Painel de listagem
        JPanel painelListagem = criarPainelListagem();
        painelCentral.add(painelListagem, BorderLayout.CENTER);

        painelPrincipal.add(painelCentral, BorderLayout.CENTER);
        setContentPane(painelPrincipal);

        // Carregar dados iniciais
        carregarTodasVacinas();
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Registrar Vacina"));
        painel.setPreferredSize(new Dimension(350, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // CPF
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel labelCpf = new JLabel("CPF do Paciente:");
        painel.add(labelCpf, gbc);

        gbc.gridy = 1;
        campoCpf = new JTextField(20);
        painel.add(campoCpf, gbc);

        // Data
        gbc.gridy = 2;
        JLabel labelData = new JLabel("Data de Aplicação (dd/MM/yyyy):");
        painel.add(labelData, gbc);

        gbc.gridy = 3;
        campoData = new JTextField(20);
        painel.add(campoData, gbc);

        // Identificação
        gbc.gridy = 4;
        JLabel labelIdentificacao = new JLabel("Identificação da Vacina:");
        painel.add(labelIdentificacao, gbc);

        gbc.gridy = 5;
        campoIdentificacao = new JTextField(20);
        painel.add(campoIdentificacao, gbc);

        // Botão salvar
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnSalvar = new JButton("Registrar Vacina");
        estilizarBotao(btnSalvar);
        btnSalvar.addActionListener(e -> registrarVacina());
        painel.add(btnSalvar, gbc);

        return painel;
    }

    private JPanel criarPainelListagem() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Histórico de Vacinas"));

        String[] colunas = {"ID", "CPF", "Paciente", "Vacina", "Data de Aplicação"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaVacinas = new JTable(modeloTabela);
        tabelaVacinas.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tabelaVacinas);

        // Botão atualizar
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAtualizar = new JButton("Atualizar");
        estilizarBotao(btnAtualizar);
        btnAtualizar.addActionListener(e -> carregarTodasVacinas());
        painelBotoes.add(btnAtualizar);

        painel.add(scroll, BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        return painel;
    }

    private void registrarVacina() {
        String cpf = campoCpf.getText().trim();
        String dataStr = campoData.getText().trim();
        String identificacao = campoIdentificacao.getText().trim();

        if (cpf.isEmpty() || dataStr.isEmpty() || identificacao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, preencha todos os campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate data = LocalDate.parse(dataStr, DateTimeFormatter.DATE_TIME_FORMATTER);
            vacinaService.salvarVacina(cpf, data, identificacao);
            JOptionPane.showMessageDialog(this, "Vacina registrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            
            // Limpar campos
            campoCpf.setText("");
            campoData.setText("");
            campoIdentificacao.setText("");
            
            // Atualizar tabela
            carregarTodasVacinas();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar vacina: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTodasVacinas() {
        modeloTabela.setRowCount(0);
        List<Vacina> vacinas = vacinaService.buscarTodasVacinas();
        
        for (Vacina vacina : vacinas) {
            Object[] linha = {
                vacina.getId(),
                vacina.getPaciente().getCpf(),
                vacina.getPaciente().getNomeCompleto(),
                vacina.getIdentificacao(),
                vacina.getDataAplicacao().format(DateTimeFormatter.DATE_TIME_FORMATTER)
            };
            modeloTabela.addRow(linha);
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

