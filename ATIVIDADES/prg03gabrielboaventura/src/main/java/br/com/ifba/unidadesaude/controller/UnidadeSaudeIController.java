/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.unidadesaude.controller;

import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import java.util.List;

/**
 *
 * @author gabri
 */
public interface UnidadeSaudeIController {

    UnidadeSaude save(UnidadeSaude unidadeSaude);

    UnidadeSaude update(UnidadeSaude unidadeSaude);

    void delete(UnidadeSaude unidadeSaude);

    UnidadeSaude findById(Long id);

    UnidadeSaude findByCnes(String cnes);

    List<UnidadeSaude> findAll();
}
