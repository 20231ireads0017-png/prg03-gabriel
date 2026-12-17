/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.medico.controller;

import br.com.ifba.medico.entity.Medico;
import java.util.List;

/**
 *
 * @author gabri
 */
public interface MedicoIController {

    Medico save(Medico medico);

    Medico update(Medico medico);

    void delete(Medico medico);

    Medico findById(Long id);

    Medico findByCrm(String crm);

    List<Medico> findAll();

    List<Medico> findByEspecialidadeId(Long especialidadeId);

    List<Medico> findByUnidadeSaudeId(Long unidadeSaudeId);
}
