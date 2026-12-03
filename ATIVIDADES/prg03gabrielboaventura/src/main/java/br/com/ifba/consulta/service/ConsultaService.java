/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.service;

import br.com.ifba.atendimento.validar.ValidadorAtendimento;
import br.com.ifba.consulta.dao.ConsultaIDao;
import br.com.ifba.consulta.entity.Consulta;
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
public class ConsultaService implements ConsultaIService {

    @NonNull
    private final ConsultaIDao dao;

    @Override
    public Consulta save(Consulta consulta) {
        validarConsulta(consulta);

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

        dao.delete(consulta);
        log.info("Consulta excluída com sucesso.");
    }

    @Override
    public List<Consulta> findAll() {
        List<Consulta> consultas = dao.findAll();
        log.debug("Quantidade de consultas encontradas: {}", consultas.size());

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
        if (!ValidadorAtendimento.dataValida(consulta.getData())) {
            log.warn("Operação rejeitada: data da consulta inválida.");
            throw new IllegalArgumentException(
                    "Informe uma data válida no formato dd/MM/yyyy.");
        }
    }
}