/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.unidadesaude.controller;

import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.unidadesaude.service.UnidadeSaudeIService;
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
public class UnidadeSaudeController
        implements UnidadeSaudeIController {

    @NonNull
    private final UnidadeSaudeIService service;

    @Override
    public UnidadeSaude save(UnidadeSaude unidadeSaude) {
        return service.save(unidadeSaude);
    }

    @Override
    public UnidadeSaude update(UnidadeSaude unidadeSaude) {
        return service.update(unidadeSaude);
    }

    @Override
    public void delete(UnidadeSaude unidadeSaude) {
        service.delete(unidadeSaude);
    }

    @Override
    public UnidadeSaude findById(Long id) {
        return service.findById(id);
    }

    @Override
    public UnidadeSaude findByCnes(String cnes) {
        return service.findByCnes(cnes);
    }

    @Override
    public List<UnidadeSaude> findAll() {
        return service.findAll();
    }
}
