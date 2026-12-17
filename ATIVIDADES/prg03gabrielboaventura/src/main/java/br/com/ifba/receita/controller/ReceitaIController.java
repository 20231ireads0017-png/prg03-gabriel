/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.receita.controller;

import br.com.ifba.receita.entity.Receita;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author gabri
 */
public interface ReceitaIController {

    Receita save(Receita receita);

    Receita update(Receita receita);

    void delete(Receita receita);

    Receita findById(Long id);

    List<Receita> findAll();

    List<Receita> findByConsultaId(Long consultaId);

    List<Receita> findByMedicamento(String medicamento);

    List<Receita> findByDataEmissao(LocalDate dataEmissao);
}
