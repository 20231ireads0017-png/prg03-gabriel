/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.especialidade.service;

import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.especialidade.repository.EspecialidadeRepository;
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
public class EspecialidadeService implements EspecialidadeIService {

    @NonNull
    private final EspecialidadeRepository repository;

    @Override
    public Especialidade save(Especialidade especialidade) {
        validarEspecialidade(especialidade);

        if (especialidade.getId() != null) {
            throw new IllegalArgumentException(
                    "A especialidade já possui um identificador.");
        }

        if (repository.existsByNome(especialidade.getNome())) {
            log.warn("Cadastro rejeitado: especialidade duplicada.");

            throw new IllegalArgumentException(
                    "Já existe uma especialidade com este nome.");
        }

        Especialidade salva = repository.save(especialidade);

        log.info("Especialidade cadastrada com sucesso.");

        return salva;
    }

    @Override
    public Especialidade update(Especialidade especialidade) {
        validarEspecialidade(especialidade);

        Especialidade existente = findById(especialidade.getId());

        if (repository.existsByNomeAndIdNot(
                especialidade.getNome(), especialidade.getId())) {

            log.warn("Atualização rejeitada: especialidade duplicada.");

            throw new IllegalArgumentException(
                    "Já existe outra especialidade com este nome.");
        }

        existente.setNome(especialidade.getNome());
        existente.setDescricao(especialidade.getDescricao());

        Especialidade atualizada = repository.save(existente);

        log.info("Especialidade atualizada com sucesso.");

        return atualizada;
    }

    @Override
    public void delete(Especialidade especialidade) {
        if (especialidade == null) {
            throw new IllegalArgumentException(
                    "Especialidade inválida.");
        }

        Especialidade existente = findById(especialidade.getId());

        try {
            repository.delete(existente);
            repository.flush();

            log.info("Especialidade excluída com sucesso.");

        } catch (DataIntegrityViolationException e) {
            log.warn("Exclusão rejeitada: especialidade vinculada.");

            throw new IllegalArgumentException(
                    "Não é possível excluir uma especialidade vinculada a médicos.");
        }
    }

    @Override
    public Especialidade findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "O identificador é obrigatório.");
        }

        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Especialidade não encontrada."));
    }

    @Override
    public Especialidade findByNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da especialidade é obrigatório.");
        }

        return repository.findByNome(nome.trim());
    }

    @Override
    public List<Especialidade> findAll() {
        List<Especialidade> especialidades = repository.findAll();

        log.debug("Quantidade de especialidades encontradas: {}",
                especialidades.size());

        return especialidades;
    }

    private void validarEspecialidade(Especialidade especialidade) {
        if (especialidade == null) {
            throw new IllegalArgumentException(
                    "Especialidade não pode ser nula.");
        }

        if (especialidade.getNome() == null
                || especialidade.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "O nome da especialidade é obrigatório.");
        }

        especialidade.setNome(especialidade.getNome().trim());

        if (especialidade.getNome().length() > 255) {
            throw new IllegalArgumentException(
                    "O nome deve possuir até 255 caracteres.");
        }

        if (especialidade.getDescricao() != null
                && especialidade.getDescricao().length() > 255) {

            throw new IllegalArgumentException(
                    "A descrição deve possuir até 255 caracteres.");
        }
    }
}