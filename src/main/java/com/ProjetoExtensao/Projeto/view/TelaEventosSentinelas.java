package com.ProjetoExtensao.Projeto.view;

import com.ProjetoExtensao.Projeto.infra.Cores;
import com.ProjetoExtensao.Projeto.infra.DateTimeFormatter;
import com.ProjetoExtensao.Projeto.infra.PanelsFactory;
import com.ProjetoExtensao.Projeto.models.EventoSentinela;
import com.ProjetoExtensao.Projeto.servicos.EventoSentinelaService;
import com.ProjetoExtensao.Projeto.servicos.NavigationService;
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
public class TelaEventosSentinelas extends JFrame {
    @Autowired
    private PanelsFactory panelsFactory;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private EventoSentinelaService eventoSentinelaService;

    private JTextField campoCpf;
    private JComboBox<String> comboTipoEvento;
    private JTextField campoData;
    private JTextArea areaDescricao;
    private JTable tabelaEventos;
    private DefaultTableModel modeloTabela;

    @PostConstruct
    private void initUI() {
        setTitle("Recanto do Sagrado Coração - Eventos Sentinelas");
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
        JLabel titulo = new JLabel("Eventos Sentinelas");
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
        carregarTodosEventos();
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Registrar Evento Sentinela"));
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

        // Tipo de Evento
        gbc.gridy = 2;
        JLabel labelTipo = new JLabel("Tipo de Evento:");
        painel.add(labelTipo, gbc);

        gbc.gridy = 3;
        String[] tipos = {"Queda", "Diarreia", "Desnutrição", "Tentativa de Suicídio", "Agravos Institucionais", "Outros"};
        comboTipoEvento = new JComboBox<>(tipos);
        painel.add(comboTipoEvento, gbc);

        // Data
        gbc.gridy = 4;
        JLabel labelData = new JLabel("Data de Ocorrência (dd/MM/yyyy):");
        painel.add(labelData, gbc);

        gbc.gridy = 5;
        campoData = new JTextField(20);
        painel.add(campoData, gbc);

        // Descrição
        gbc.gridy = 6;
        JLabel labelDescricao = new JLabel("Descrição:");
        painel.add(labelDescricao, gbc);

        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        areaDescricao = new JTextArea(5, 20);
        areaDescricao.setLineWrap(true);
        areaDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(areaDescricao);
        painel.add(scrollDescricao, gbc);

        // Botão salvar
        gbc.gridy = 8;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnSalvar = new JButton("Registrar Evento");
        estilizarBotao(btnSalvar);
        btnSalvar.addActionListener(e -> registrarEvento());
        painel.add(btnSalvar, gbc);

        return painel;
    }

    private JPanel criarPainelListagem() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(new TitledBorder("Eventos Registrados"));

        String[] colunas = {"ID", "CPF", "Paciente", "Tipo de Evento", "Data de Ocorrência", "Descrição"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaEventos = new JTable(modeloTabela);
        tabelaEventos.setRowHeight(25);
        tabelaEventos.getColumnModel().getColumn(5).setPreferredWidth(300);
        JScrollPane scroll = new JScrollPane(tabelaEventos);

        // Botão atualizar
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAtualizar = new JButton("Atualizar");
        estilizarBotao(btnAtualizar);
        btnAtualizar.addActionListener(e -> carregarTodosEventos());
        painelBotoes.add(btnAtualizar);

        painel.add(scroll, BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        return painel;
    }

    private void registrarEvento() {
        String cpf = campoCpf.getText().trim();
        String tipoEvento = (String) comboTipoEvento.getSelectedItem();
        String dataStr = campoData.getText().trim();
        String descricao = areaDescricao.getText().trim();

        if (cpf.isEmpty() || dataStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, preencha CPF e data.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate data = LocalDate.parse(dataStr, DateTimeFormatter.DATE_TIME_FORMATTER);
            eventoSentinelaService.registrarEvento(cpf, tipoEvento, data, descricao, null);
            JOptionPane.showMessageDialog(this, "Evento registrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            
            // Limpar campos
            campoCpf.setText("");
            campoData.setText("");
            areaDescricao.setText("");
            
            // Atualizar tabela
            carregarTodosEventos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar evento: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTodosEventos() {
        modeloTabela.setRowCount(0);
        List<EventoSentinela> eventos = eventoSentinelaService.buscarTodosEventos();
        
        for (EventoSentinela evento : eventos) {
            Object[] linha = {
                evento.getId(),
                evento.getPaciente().getCpf(),
                evento.getPaciente().getNomeCompleto(),
                evento.getTipoEvento(),
                evento.getDataOcorrencia().format(DateTimeFormatter.DATE_TIME_FORMATTER),
                evento.getDescricao() != null ? evento.getDescricao() : ""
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

