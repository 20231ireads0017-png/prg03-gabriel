/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.paciente.service;

import br.com.ifba.paciente.dao.PacienteIDao;
import br.com.ifba.paciente.entity.Paciente;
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
public class PacienteService implements PacienteIService {

    @NonNull
    private final PacienteIDao dao;

    @Override
    public Paciente save(Paciente paciente) {
        validarPaciente(paciente);

        // Impede o cadastro de cartões SUS duplicados.
        if (dao.existsByCartaoSus(paciente.getCartaoSus())) {
            log.warn("Cadastro rejeitado: cartão SUS já cadastrado.");
            throw new IllegalArgumentException(
                    "Já existe um paciente com este cartão SUS.");
        }

        Paciente salvo = dao.save(paciente);
        log.info("Paciente cadastrado com sucesso.");

        return salvo;
    }

    @Override
    public Paciente update(Paciente paciente) {
        validarPaciente(paciente);

        Paciente existente
                = dao.findByCartaoSus(paciente.getCartaoSus());

        if (existente == null) {
            log.warn("Atualização rejeitada: paciente não encontrado.");
            throw new IllegalArgumentException(
                    "Paciente não encontrado.");
        }

        // Atualiza a entidade existente sem modificar seu identificador.
        existente.setNome(paciente.getNome());
        existente.setCartaoSus(paciente.getCartaoSus());

        Paciente atualizado = dao.save(existente);
        log.info("Paciente atualizado com sucesso.");

        return atualizado;
    }

    @Override
    public void delete(Paciente paciente) {
        if (paciente == null || paciente.getCartaoSus() == null) {
            throw new IllegalArgumentException(
                    "Paciente inválido.");
        }

        Paciente existente
                = dao.findByCartaoSus(paciente.getCartaoSus());

        if (existente == null) {
            log.warn("Exclusão rejeitada: paciente não encontrado.");
            throw new IllegalArgumentException(
                    "Paciente não encontrado.");
        }

        dao.delete(existente);
        log.info("Paciente excluído com sucesso.");
    }

    @Override
    public Paciente findByCartaoSus(String cartaoSus) {
        if (cartaoSus == null || cartaoSus.isBlank()) {
            throw new IllegalArgumentException(
                    "O cartão SUS é obrigatório.");
        }

        return dao.findByCartaoSus(cartaoSus);
    }

    @Override
    public List<Paciente> findAll() {
        List<Paciente> pacientes = dao.findAll();
        log.debug("Quantidade de pacientes encontrados: {}", pacientes.size());

        return pacientes;
    }

    private void validarPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException(
                    "Paciente não pode ser nulo.");
        }

        if (paciente.getNome() == null
                || paciente.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do paciente é obrigatório.");
        }

        if (paciente.getCartaoSus() == null
                || paciente.getCartaoSus().isBlank()) {
            throw new IllegalArgumentException(
                    "O cartão SUS é obrigatório.");
        }
    }
}