/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.medico.controller;

import br.com.ifba.medico.entity.Medico;
import br.com.ifba.medico.service.MedicoIService;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/**
 *
 * @author gabri
 */
@Controller
@RequiredArgsConstructor
public class MedicoController implements MedicoIController {

    @NonNull
    private final MedicoIService service;

    @Override
    public Medico save(Medico medico) {
        return service.save(medico);
    }

    @Override
    public Medico update(Medico medico) {
        return service.update(medico);
    }

    @Override
    public void delete(Medico medico) {
        service.delete(medico);
    }

    @Override
    public Medico findById(Long id) {
        return service.findById(id);
    }

    @Override
    public Medico findByCrm(String crm) {
        return service.findByCrm(crm);
    }

    @Override
    public List<Medico> findAll() {
        return service.findAll();
    }

    @Override
    public List<Medico> findByEspecialidadeId(
            Long especialidadeId) {

        return service.findByEspecialidadeId(
                especialidadeId);
    }

    @Override
    public List<Medico> findByUnidadeSaudeId(
            Long unidadeSaudeId) {

        return service.findByUnidadeSaudeId(
                unidadeSaudeId);
    }
}
