/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.receita.repository;

import br.com.ifba.receita.entity.Receita;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author gabri
 */
public interface ReceitaRepository
        extends JpaRepository<Receita, Long> {

    List<Receita> findByConsultaId(Long consultaId);

    List<Receita> findByMedicamentoContainingIgnoreCase(
            String medicamento);

    List<Receita> findByDataEmissao(LocalDate dataEmissao);
}
