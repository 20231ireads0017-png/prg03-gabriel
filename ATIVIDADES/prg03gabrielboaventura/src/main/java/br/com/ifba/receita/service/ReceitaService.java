/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.receita.service;

import br.com.ifba.receita.entity.Receita;
import br.com.ifba.receita.repository.ReceitaRepository;
import br.com.ifba.consulta.repository.ConsultaRepository;
import java.time.LocalDate;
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
public class ReceitaService implements ReceitaIService {

    @NonNull
    private final ReceitaRepository repository;

    @NonNull
    private final ConsultaRepository consultaRepository;

    @Override
    public Receita save(Receita receita) {
        validarReceita(receita);

        if (receita.getId() != null) {
            throw new IllegalArgumentException(
                    "A receita já possui um identificador.");
        }

        Receita salva = repository.save(receita);

        log.info("Receita cadastrada com sucesso.");

        return salva;
    }

    @Override
    public Receita update(Receita receita) {
        validarReceita(receita);

        Receita existente = findById(receita.getId());

        existente.setMedicamento(receita.getMedicamento());
        existente.setDosagem(receita.getDosagem());
        existente.setInstrucoes(receita.getInstrucoes());
        existente.setDataEmissao(receita.getDataEmissao());
        existente.setConsulta(receita.getConsulta());

        Receita atualizada = repository.save(existente);

        log.info("Receita atualizada com sucesso.");

        return atualizada;
    }

    @Override
    public void delete(Receita receita) {
        if (receita == null) {
            throw new IllegalArgumentException(
                    "Receita inválida.");
        }

        Receita existente = findById(receita.getId());

        repository.delete(existente);

        log.info("Receita excluída com sucesso.");
    }

    @Override
    public Receita findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "O identificador é obrigatório.");
        }

        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Receita não encontrada."));
    }

    @Override
    public List<Receita> findAll() {
        List<Receita> receitas = repository.findAll();

        log.debug("Quantidade de receitas encontradas: {}",
                receitas.size());

        return receitas;
    }

    @Override
    public List<Receita> findByConsultaId(Long consultaId) {
        if (consultaId == null
                || !consultaRepository.existsById(consultaId)) {

            throw new IllegalArgumentException(
                    "Consulta não encontrada.");
        }

        return repository.findByConsultaId(consultaId);
    }

    @Override
    public List<Receita> findByMedicamento(String medicamento) {
        if (medicamento == null || medicamento.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do medicamento é obrigatório.");
        }

        return repository.findByMedicamentoContainingIgnoreCase(
                medicamento.trim());
    }

    @Override
    public List<Receita> findByDataEmissao(
            LocalDate dataEmissao) {

        if (dataEmissao == null) {
            throw new IllegalArgumentException(
                    "A data de emissão é obrigatória.");
        }

        return repository.findByDataEmissao(dataEmissao);
    }

    private void validarReceita(Receita receita) {
        if (receita == null) {
            throw new IllegalArgumentException(
                    "Receita não pode ser nula.");
        }

        if (receita.getMedicamento() == null
                || receita.getMedicamento().isBlank()) {

            throw new IllegalArgumentException(
                    "O medicamento é obrigatório.");
        }

        receita.setMedicamento(
                receita.getMedicamento().trim());

        if (receita.getMedicamento().length() > 255) {
            throw new IllegalArgumentException(
                    "O medicamento deve possuir até 255 caracteres.");
        }

        if (receita.getDosagem() == null
                || receita.getDosagem().isBlank()) {

            throw new IllegalArgumentException(
                    "A dosagem é obrigatória.");
        }

        receita.setDosagem(receita.getDosagem().trim());

        if (receita.getDosagem().length() > 255) {
            throw new IllegalArgumentException(
                    "A dosagem deve possuir até 255 caracteres.");
        }

        if (receita.getInstrucoes() == null
                || receita.getInstrucoes().isBlank()) {

            throw new IllegalArgumentException(
                    "As instruções são obrigatórias.");
        }

        receita.setInstrucoes(
                receita.getInstrucoes().trim());

        if (receita.getInstrucoes().length() > 255) {
            throw new IllegalArgumentException(
                    "As instruções devem possuir até 255 caracteres.");
        }

        if (receita.getDataEmissao() == null) {
            throw new IllegalArgumentException(
                    "A data de emissão é obrigatória.");
        }

        if (receita.getDataEmissao().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "A data de emissão não pode ser futura.");
        }

        if (receita.getConsulta() == null
                || receita.getConsulta().getId() == null) {

            throw new IllegalArgumentException(
                    "A consulta é obrigatória.");
        }

        // Verifica se a consulta existe no banco
        receita.setConsulta(
                consultaRepository.findById(
                        receita.getConsulta().getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Consulta não encontrada.")));
    }
}
