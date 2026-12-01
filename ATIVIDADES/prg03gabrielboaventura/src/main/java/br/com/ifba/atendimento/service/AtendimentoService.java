/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.atendimento.service;

import br.com.ifba.atendimento.entity.Atendimento;
import br.com.ifba.atendimento.entity.ProcessadorAtendimento;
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
public class AtendimentoService implements AtendimentoIService {

    @NonNull
    private final ProcessadorAtendimento processador;

    @Override
    public String processar(Atendimento atendimento) {
        if (atendimento == null) {
            throw new IllegalArgumentException(
                    "Atendimento não pode ser nulo.");
        }

        if (atendimento.getEspecialidade() == null
                || atendimento.getEspecialidade().isBlank()) {
            throw new IllegalArgumentException(
                    "A especialidade é obrigatória.");
        }

        if (atendimento.getData() == null
                || atendimento.getData().isBlank()) {
            throw new IllegalArgumentException(
                    "A data do atendimento é obrigatória.");
        }

        String resultado = processador.processar(atendimento);

        log.info("Atendimento processado com sucesso.");

        return resultado;
    }
}