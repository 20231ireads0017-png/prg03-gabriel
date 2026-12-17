/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.com.ifba.especialidade.service;

import br.com.ifba.especialidade.entity.Especialidade;
import java.util.List;

/**
 *
 * @author gabri
 */
public interface EspecialidadeIService {

    Especialidade save(Especialidade especialidade);

    Especialidade update(Especialidade especialidade);

    void delete(Especialidade especialidade);

    Especialidade findById(Long id);

    Especialidade findByNome(String nome);

    List<Especialidade> findAll();
}