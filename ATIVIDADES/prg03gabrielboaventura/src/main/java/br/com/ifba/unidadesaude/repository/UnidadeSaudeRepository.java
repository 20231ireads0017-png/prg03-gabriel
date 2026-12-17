/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.unidadesaude.repository;

import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author gabri
 */
public interface UnidadeSaudeRepository
        extends JpaRepository<UnidadeSaude, Long> {

    UnidadeSaude findByCnes(String cnes);

    boolean existsByCnes(String cnes);

    boolean existsByCnesAndIdNot(String cnes, Long id);
}
