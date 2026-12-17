/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.unidadesaude.service;

import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.unidadesaude.repository.UnidadeSaudeRepository;
import java.util.List;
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
public class UnidadeSaudeService implements UnidadeSaudeIService {

    @NonNull
    private final UnidadeSaudeRepository repository;

    @Override
    public UnidadeSaude save(UnidadeSaude unidadeSaude) {
        validarUnidadeSaude(unidadeSaude);

        if (unidadeSaude.getId() != null) {
            throw new IllegalArgumentException(
                    "A unidade de saúde já possui um identificador.");
        }

        if (repository.existsByCnes(unidadeSaude.getCnes())) {
            log.warn("Cadastro rejeitado: CNES duplicado.");

            throw new IllegalArgumentException(
                    "Já existe uma unidade de saúde com este CNES.");
        }

        UnidadeSaude salva = repository.save(unidadeSaude);

        log.info("Unidade de saúde cadastrada com sucesso.");

        return salva;
    }

    @Override
    public UnidadeSaude update(UnidadeSaude unidadeSaude) {
        validarUnidadeSaude(unidadeSaude);

        UnidadeSaude existente = findById(unidadeSaude.getId());

        if (repository.existsByCnesAndIdNot(
                unidadeSaude.getCnes(), unidadeSaude.getId())) {

            log.warn("Atualização rejeitada: CNES duplicado.");

            throw new IllegalArgumentException(
                    "Já existe outra unidade de saúde com este CNES.");
        }

        existente.setNome(unidadeSaude.getNome());
        existente.setCnes(unidadeSaude.getCnes());
        existente.setEndereco(unidadeSaude.getEndereco());
        existente.setTelefone(unidadeSaude.getTelefone());

        UnidadeSaude atualizada = repository.save(existente);

        log.info("Unidade de saúde atualizada com sucesso.");

        return atualizada;
    }

    @Override
    public void delete(UnidadeSaude unidadeSaude) {
        if (unidadeSaude == null) {
            throw new IllegalArgumentException(
                    "Unidade de saúde inválida.");
        }

        UnidadeSaude existente = findById(unidadeSaude.getId());

        try {
            repository.delete(existente);
            repository.flush();

            log.info("Unidade de saúde excluída com sucesso.");

        } catch (DataIntegrityViolationException e) {
            log.warn("Exclusão rejeitada: unidade de saúde vinculada.");

            throw new IllegalArgumentException(
                    "Não é possível excluir uma unidade de saúde "
                    + "vinculada a médicos ou exames.", e);
        }
    }

    @Override
    public UnidadeSaude findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "O identificador é obrigatório.");
        }

        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unidade de saúde não encontrada."));
    }

    @Override
    public UnidadeSaude findByCnes(String cnes) {
        if (cnes == null || !cnes.trim().matches("[0-9]{7}")) {
            throw new IllegalArgumentException(
                    "O CNES deve possuir exatamente 7 números.");
        }

        return repository.findByCnes(cnes.trim());
    }

    @Override
    public List<UnidadeSaude> findAll() {
        List<UnidadeSaude> unidades = repository.findAll();

        log.debug("Quantidade de unidades de saúde encontradas: {}",
                unidades.size());

        return unidades;
    }

    private void validarUnidadeSaude(UnidadeSaude unidadeSaude) {
        if (unidadeSaude == null) {
            throw new IllegalArgumentException(
                    "Unidade de saúde não pode ser nula.");
        }

        if (unidadeSaude.getNome() == null
                || unidadeSaude.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "O nome da unidade de saúde é obrigatório.");
        }

        unidadeSaude.setNome(unidadeSaude.getNome().trim());

        if (unidadeSaude.getNome().length() > 255) {
            throw new IllegalArgumentException(
                    "O nome deve possuir até 255 caracteres.");
        }

        if (unidadeSaude.getCnes() == null
                || !unidadeSaude.getCnes().trim().matches("[0-9]{7}")) {

            throw new IllegalArgumentException(
                    "O CNES deve possuir exatamente 7 números.");
        }

        unidadeSaude.setCnes(unidadeSaude.getCnes().trim());

        if (unidadeSaude.getEndereco() == null
                || unidadeSaude.getEndereco().isBlank()) {

            throw new IllegalArgumentException(
                    "O endereço é obrigatório.");
        }

        unidadeSaude.setEndereco(unidadeSaude.getEndereco().trim());

        if (unidadeSaude.getEndereco().length() > 255) {
            throw new IllegalArgumentException(
                    "O endereço deve possuir até 255 caracteres.");
        }

        if (unidadeSaude.getTelefone() != null) {
            unidadeSaude.setTelefone(
                    unidadeSaude.getTelefone().trim());

            if (unidadeSaude.getTelefone().length() > 20) {
                throw new IllegalArgumentException(
                        "O telefone deve possuir até 20 caracteres.");
            }
        }
    }
}
