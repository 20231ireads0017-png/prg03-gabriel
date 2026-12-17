/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.exame.service;

import br.com.ifba.atendimento.validar.ValidadorAtendimento;
import br.com.ifba.exame.dao.ExameIDao;
import br.com.ifba.exame.entity.Exame;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 *
 * @author gabri
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExameService implements ExameIService {

    @NonNull
    private final ExameIDao dao;

    @Override
    public Exame save(Exame exame) {
        validarExame(exame);

        Exame salvo = dao.save(exame);

        log.info("Exame cadastrado com sucesso.");

        return salvo;
    }

    @Override
    public Exame update(Exame exame) {
        validarExame(exame);

        if (!existeExame(exame)) {
            log.warn("Atualização rejeitada: exame não encontrado.");

            throw new IllegalArgumentException(
                    "Exame não encontrado.");
        }

        Exame atualizado = dao.save(exame);

        log.info("Exame atualizado com sucesso.");

        return atualizado;
    }

    @Override
    public void delete(Exame exame) {
        if (exame == null) {
            throw new IllegalArgumentException(
                    "Exame não pode ser nulo.");
        }

        if (!existeExame(exame)) {
            log.warn("Exclusão rejeitada: exame não encontrado.");

            throw new IllegalArgumentException(
                    "Exame não encontrado.");
        }

        dao.delete(exame);

        log.info("Exame excluído com sucesso.");
    }

    @Override
    public List<Exame> findAll() {
        List<Exame> exames = dao.findAll();

        log.debug("Quantidade de exames encontrados: {}",
                exames.size());

        return exames;
    }

    private boolean existeExame(Exame exame) {
        return exame.getId() != null
                && dao.existsById(exame.getId());
    }

    private void validarExame(Exame exame) {
        if (exame == null) {
            throw new IllegalArgumentException(
                    "Exame não pode ser nulo.");
        }

        if (exame.getEspecialidade() == null
                || exame.getEspecialidade().isBlank()) {

            throw new IllegalArgumentException(
                    "A especialidade é obrigatória.");
        }

        if (exame.getData() == null
                || exame.getData().isBlank()) {

            throw new IllegalArgumentException(
                    "A data do exame é obrigatória.");
        }

        // Valida o formato e a existência da data.
        if (!ValidadorAtendimento.dataValida(exame.getData())) {
            log.warn("Operação rejeitada: data do exame inválida.");

            throw new IllegalArgumentException(
                    "Informe uma data válida no formato dd/MM/yyyy.");
        }

        // Valida o vínculo com o paciente, quando informado.
        if (exame.getPaciente() != null
                && exame.getPaciente().getId() == null) {

            log.warn("Operação rejeitada: paciente sem identificador.");

            throw new IllegalArgumentException(
                    "Selecione um paciente cadastrado.");
        }

        // Valida o vínculo com a unidade de saúde, quando informada.
        if (exame.getUnidadeSaude() != null
                && exame.getUnidadeSaude().getId() == null) {

            log.warn("Operação rejeitada: unidade sem identificador.");

            throw new IllegalArgumentException(
                    "Selecione uma unidade de saúde cadastrada.");
        }
    }
}