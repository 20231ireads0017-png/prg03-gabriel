/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.service;

import br.com.ifba.atendimento.validar.ValidadorAtendimento;
import br.com.ifba.consulta.dao.ConsultaIDao;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.entity.StatusConsulta;
import java.util.List;
import java.util.Objects;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 *
 * @author gabri
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConsultaService implements ConsultaIService {

    @NonNull
    private final ConsultaIDao dao;

    @Override
    public Consulta save(Consulta consulta) {
        validarConsulta(consulta);
        validarLimiteAtendimentos(consulta);

        Consulta salva = dao.save(consulta);

        log.info("Consulta cadastrada com sucesso.");

        return salva;
    }

    @Override
    public Consulta update(Consulta consulta) {
        validarConsulta(consulta);

        if (!existeConsulta(consulta)) {
            log.warn("Atualização rejeitada: consulta não encontrada.");

            throw new IllegalArgumentException(
                    "Consulta não encontrada.");
        }

        validarLimiteAtendimentos(consulta);

        Consulta atualizada = dao.save(consulta);

        log.info("Consulta atualizada com sucesso.");

        return atualizada;
    }

    @Override
    public void delete(Consulta consulta) {
        if (consulta == null) {
            throw new IllegalArgumentException(
                    "Consulta não pode ser nula.");
        }

        if (!existeConsulta(consulta)) {
            log.warn("Exclusão rejeitada: consulta não encontrada.");

            throw new IllegalArgumentException(
                    "Consulta não encontrada.");
        }

        try {
            dao.delete(consulta);

            log.info("Consulta excluída com sucesso.");

        } catch (DataIntegrityViolationException e) {
            log.warn("Exclusão rejeitada: consulta vinculada.");

            throw new IllegalArgumentException(
                    "Não é possível excluir uma consulta "
                    + "que possui registros vinculados.", e);
        }
    }

    @Override
    public List<Consulta> findAll() {
        List<Consulta> consultas = dao.findAll();

        log.debug("Quantidade de consultas encontradas: {}",
                consultas.size());

        return consultas;
    }

    private boolean existeConsulta(Consulta consulta) {
        return consulta.getId() != null
                && dao.existsById(consulta.getId());
    }

    private void validarConsulta(Consulta consulta) {
        if (consulta == null) {
            throw new IllegalArgumentException(
                    "Consulta não pode ser nula.");
        }

        // Valida o médico quando informado.
        if (consulta.getMedico() != null) {

            if (consulta.getMedico().getId() == null) {
                throw new IllegalArgumentException(
                        "Selecione um médico cadastrado.");
            }

            if (consulta.getMedico().getEspecialidade() == null) {
                throw new IllegalArgumentException(
                        "O médico não possui especialidade.");
            }

            // Utiliza a especialidade do médico selecionado.
            consulta.setEspecialidade(
                    consulta.getMedico()
                            .getEspecialidade()
                            .getNome());
        }

        if (consulta.getEspecialidade() == null
                || consulta.getEspecialidade().isBlank()) {

            throw new IllegalArgumentException(
                    "A especialidade é obrigatória.");
        }

        if (consulta.getData() == null
                || consulta.getData().isBlank()) {

            throw new IllegalArgumentException(
                    "A data da consulta é obrigatória.");
        }

        // Valida o formato e a existência da data.
        if (!ValidadorAtendimento.dataValida(
                consulta.getData())) {

            log.warn("Operação rejeitada: data da consulta inválida.");

            throw new IllegalArgumentException(
                    "Informe uma data válida no formato dd/MM/yyyy.");
        }
    }

    private void validarLimiteAtendimentos(Consulta consulta) {

        // Consultas sem médico ou canceladas não ocupam vagas.
        if (consulta.getMedico() == null
                || consulta.getStatus() == StatusConsulta.CANCELADA) {
            return;
        }

        Long medicoId = consulta.getMedico().getId();

        Integer limite = consulta.getMedico()
                .getLimiteAtendimentosDiarios();

        if (limite == null || limite <= 0) {
            throw new IllegalArgumentException(
                    "O médico possui um limite diário inválido.");
        }

        long quantidade = dao.findAll().stream()

                // Considera apenas consultas com médico.
                .filter(c -> c.getMedico() != null)

                // Considera apenas o médico selecionado.
                .filter(c -> Objects.equals(
                        c.getMedico().getId(), medicoId))

                // Considera apenas a mesma data.
                .filter(c -> Objects.equals(
                        c.getData(), consulta.getData()))

                // Desconsidera consultas canceladas.
                .filter(c -> c.getStatus()
                        != StatusConsulta.CANCELADA)

                // Não contabiliza a própria consulta na atualização.
                .filter(c -> consulta.getId() == null
                        || !Objects.equals(
                                c.getId(), consulta.getId()))

                .count();

        if (quantidade >= limite) {

            log.warn("Agendamento rejeitado: limite diário atingido.");

            throw new IllegalArgumentException(
                    "O médico " + consulta.getMedico().getNome()
                    + " atingiu o limite de " + limite
                    + " atendimentos para o dia "
                    + consulta.getData() + ".");
        }
    }
}