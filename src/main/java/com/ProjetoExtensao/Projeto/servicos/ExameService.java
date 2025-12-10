package com.ProjetoExtensao.Projeto.servicos;

import com.ProjetoExtensao.Projeto.models.Consulta;
import com.ProjetoExtensao.Projeto.models.Exame;
import com.ProjetoExtensao.Projeto.models.ProntuarioMedico;
import com.ProjetoExtensao.Projeto.repositorios.ExameRepositorio;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class ExameService {
    private ExameRepositorio exameRepositorio;
    private ProntuarioService prontuarioService;

    public Exame solicitarExame(Long prontuarioId, String tipoExame, LocalDate dataSolicitacao, Consulta consulta) {
        ProntuarioMedico prontuario = prontuarioService.buscarPorPacienteId(prontuarioId);
        Exame exame = new Exame(tipoExame, dataSolicitacao, "SOLICITADO", prontuario);
        exame.setConsulta(consulta);
        return exameRepositorio.save(exame);
    }

    public Exame vincularResultado(Long exameId, String resultado, LocalDate dataResultado) {
        Exame exame = exameRepositorio.findById(exameId)
                .orElseThrow(() -> new RuntimeException("Exame não encontrado"));
        exame.setResultado(resultado);
        exame.setDataResultado(dataResultado);
        exame.setStatus("REALIZADO");
        return exameRepositorio.save(exame);
    }

    public List<Exame> buscarExamesPorProntuario(ProntuarioMedico prontuario) {
        return exameRepositorio.findByProntuarioMedico(prontuario);
    }

    public Exame buscarExamePorId(Long id) {
        return exameRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Exame não encontrado"));
    }
}

