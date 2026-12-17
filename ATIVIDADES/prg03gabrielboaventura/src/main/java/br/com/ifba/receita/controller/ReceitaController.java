/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.receita.controller;

import br.com.ifba.receita.entity.Receita;
import br.com.ifba.receita.service.ReceitaIService;
import java.time.LocalDate;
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
public class ReceitaController implements ReceitaIController {

    @NonNull
    private final ReceitaIService service;

    @Override
    public Receita save(Receita receita) {
        return service.save(receita);
    }

    @Override
    public Receita update(Receita receita) {
        return service.update(receita);
    }

    @Override
    public void delete(Receita receita) {
        service.delete(receita);
    }

    @Override
    public Receita findById(Long id) {
        return service.findById(id);
    }

    @Override
    public List<Receita> findAll() {
        return service.findAll();
    }

    @Override
    public List<Receita> findByConsultaId(Long consultaId) {
        return service.findByConsultaId(consultaId);
    }

    @Override
    public List<Receita> findByMedicamento(String medicamento) {
        return service.findByMedicamento(medicamento);
    }

    @Override
    public List<Receita> findByDataEmissao(
            LocalDate dataEmissao) {

        return service.findByDataEmissao(dataEmissao);
    }
}
