/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.medico.repository;

import br.com.ifba.medico.entity.Medico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author gabri
 */
public interface MedicoRepository
        extends JpaRepository<Medico, Long> {

    Medico findByCrm(String crm);

    boolean existsByCrm(String crm);

    boolean existsByCrmAndIdNot(String crm, Long id);

    List<Medico> findByEspecialidadeId(Long especialidadeId);

    List<Medico> findByUnidadeSaudeId(Long unidadeSaudeId);
}
