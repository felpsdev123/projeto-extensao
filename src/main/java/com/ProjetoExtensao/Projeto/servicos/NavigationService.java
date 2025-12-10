package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.view.*;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@NoArgsConstructor
public class NavigationService {
    @Lazy
    @Autowired
    private TelaLogin telaLogin;

    @Lazy
    @Autowired
    private TelaGeral telaGeral;

    @Lazy
    @Autowired
    private TelaPacientes telaPacientes;

    @Autowired
    @Lazy
    private TelaCadastroPacientes telaCadastroPacientes;

    @Lazy
    @Autowired
    private TelaConsultas consulta;

    @Autowired
    @Lazy
    private TelaAgendamentoConsulta telaAgendamentoConsulta;

    @Lazy
    @Autowired
    private TelaProntuarios telaProntuarios;

    @Lazy
    @Autowired
    private TelaVacinas telaVacinas;

    @Lazy
    @Autowired
    private TelaEventosSentinelas telaEventosSentinelas;

    @Lazy
    @Autowired
    private TelaRelatorios telaRelatorios;

    public void abrirTelaLogin(){
        telaLogin.setVisible(true);
    }

    public void abrirTelaGeral() {
        telaGeral.setVisible(true);
    }

    public void abrirTelaPacientes() {
        telaPacientes.setVisible(true);
    }

    public void abrirTelaCadastroPacientes() {
        telaCadastroPacientes.setVisible(true);
    }

    public void abrirTelaConsultas() {
        consulta.setVisible(true);
    }

    public void abrirTelaAgendamentoConsultas() {
        telaAgendamentoConsulta.setVisible(true);
    }

    public void abrirTelaProntuarios() {
        telaProntuarios.setVisible(true);
    }

    public void abrirTelaVacinas() {
        telaVacinas.setVisible(true);
    }

    public void abrirTelaEventosSentinelas() {
        telaEventosSentinelas.setVisible(true);
    }

    public void abrirTelaRelatorios() {
        telaRelatorios.setVisible(true);
    }
}
