/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.medico.service;

import br.com.ifba.medico.entity.Medico;
import br.com.ifba.medico.repository.MedicoRepository;
import br.com.ifba.especialidade.service.EspecialidadeIService;
import br.com.ifba.unidadesaude.service.UnidadeSaudeIService;
import java.util.List;
import java.util.Locale;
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
public class MedicoService implements MedicoIService {

    @NonNull
    private final MedicoRepository repository;

    @NonNull
    private final EspecialidadeIService especialidadeService;

    @NonNull
    private final UnidadeSaudeIService unidadeSaudeService;

    @Override
    public Medico save(Medico medico) {
        validarMedico(medico);

        if (medico.getId() != null) {
            throw new IllegalArgumentException(
                    "O médico já possui um identificador.");
        }

        if (repository.existsByCrm(medico.getCrm())) {
            log.warn("Cadastro rejeitado: CRM duplicado.");

            throw new IllegalArgumentException(
                    "Já existe um médico com este CRM.");
        }

        Medico salvo = repository.save(medico);

        log.info("Médico cadastrado com sucesso.");

        return salvo;
    }

    @Override
    public Medico update(Medico medico) {
        validarMedico(medico);

        Medico existente = findById(medico.getId());

        if (repository.existsByCrmAndIdNot(
                medico.getCrm(), medico.getId())) {

            log.warn("Atualização rejeitada: CRM duplicado.");

            throw new IllegalArgumentException(
                    "Já existe outro médico com este CRM.");
        }

        existente.setNome(medico.getNome());
        existente.setCrm(medico.getCrm());
        existente.setTelefone(medico.getTelefone());
        existente.setEspecialidade(medico.getEspecialidade());
        existente.setUnidadeSaude(medico.getUnidadeSaude());
        existente.setLimiteAtendimentosDiarios(
                medico.getLimiteAtendimentosDiarios());

        Medico atualizado = repository.save(existente);

        log.info("Médico atualizado com sucesso.");

        return atualizado;
    }

    @Override
    public void delete(Medico medico) {
        if (medico == null) {
            throw new IllegalArgumentException(
                    "Médico inválido.");
        }

        Medico existente = findById(medico.getId());

        try {
            repository.delete(existente);
            repository.flush();

            log.info("Médico excluído com sucesso.");

        } catch (DataIntegrityViolationException e) {
            log.warn("Exclusão rejeitada: médico vinculado.");

            throw new IllegalArgumentException(
                    "Não é possível excluir um médico "
                    + "vinculado a consultas.", e);
        }
    }

    @Override
    public Medico findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "O identificador é obrigatório.");
        }

        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico não encontrado."));
    }

    @Override
    public Medico findByCrm(String crm) {
        if (crm == null || crm.isBlank()) {
            throw new IllegalArgumentException(
                    "O CRM é obrigatório.");
        }

        return repository.findByCrm(
                crm.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public List<Medico> findAll() {
        List<Medico> medicos = repository.findAll();

        log.debug("Quantidade de médicos encontrados: {}",
                medicos.size());

        return medicos;
    }

    @Override
    public List<Medico> findByEspecialidadeId(
            Long especialidadeId) {

        especialidadeService.findById(especialidadeId);

        return repository.findByEspecialidadeId(
                especialidadeId);
    }

    @Override
    public List<Medico> findByUnidadeSaudeId(
            Long unidadeSaudeId) {

        unidadeSaudeService.findById(unidadeSaudeId);

        return repository.findByUnidadeSaudeId(
                unidadeSaudeId);
    }

    private void validarMedico(Medico medico) {
        if (medico == null) {
            throw new IllegalArgumentException(
                    "Médico não pode ser nulo.");
        }

        if (medico.getNome() == null
                || medico.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "O nome do médico é obrigatório.");
        }

        medico.setNome(medico.getNome().trim());

        if (medico.getNome().length() > 255) {
            throw new IllegalArgumentException(
                    "O nome deve possuir até 255 caracteres.");
        }

        if (medico.getCrm() == null
                || medico.getCrm().isBlank()) {

            throw new IllegalArgumentException(
                    "O CRM é obrigatório.");
        }

        medico.setCrm(
                medico.getCrm().trim()
                        .toUpperCase(Locale.ROOT));

        if (medico.getCrm().length() > 255) {
            throw new IllegalArgumentException(
                    "O CRM deve possuir até 255 caracteres.");
        }

        if (medico.getTelefone() != null) {
            medico.setTelefone(medico.getTelefone().trim());

            if (medico.getTelefone().length() > 20) {
                throw new IllegalArgumentException(
                        "O telefone deve possuir até 20 caracteres.");
            }
        }

        if (medico.getLimiteAtendimentosDiarios() == null
                || medico.getLimiteAtendimentosDiarios() <= 0) {

            throw new IllegalArgumentException(
                    "O limite diário de atendimentos "
                    + "deve ser maior que zero.");
        }

        if (medico.getEspecialidade() == null
                || medico.getEspecialidade().getId() == null) {

            throw new IllegalArgumentException(
                    "A especialidade é obrigatória.");
        }

        if (medico.getUnidadeSaude() == null
                || medico.getUnidadeSaude().getId() == null) {

            throw new IllegalArgumentException(
                    "A unidade de saúde é obrigatória.");
        }

        // Verifica se os relacionamentos existem no banco
        medico.setEspecialidade(
                especialidadeService.findById(
                        medico.getEspecialidade().getId()));

        medico.setUnidadeSaude(
                unidadeSaudeService.findById(
                        medico.getUnidadeSaude().getId()));
    }
}