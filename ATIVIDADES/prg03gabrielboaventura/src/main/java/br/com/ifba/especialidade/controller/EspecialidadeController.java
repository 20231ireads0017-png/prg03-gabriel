/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.especialidade.controller;

import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.especialidade.service.EspecialidadeIService;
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
public class EspecialidadeController
        implements EspecialidadeIController {

    @NonNull
    private final EspecialidadeIService service;

    @Override
    public Especialidade save(Especialidade especialidade) {
        return service.save(especialidade);
    }

    @Override
    public Especialidade update(Especialidade especialidade) {
        return service.update(especialidade);
    }

    @Override
    public void delete(Especialidade especialidade) {
        service.delete(especialidade);
    }

    @Override
    public Especialidade findById(Long id) {
        return service.findById(id);
    }

    @Override
    public Especialidade findByNome(String nome) {
        return service.findByNome(nome);
    }

    @Override
    public List<Especialidade> findAll() {
        return service.findAll();
    }
}