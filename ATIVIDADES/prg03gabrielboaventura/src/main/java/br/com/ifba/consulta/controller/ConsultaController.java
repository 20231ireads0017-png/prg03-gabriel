/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.controller;

import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.service.ConsultaIService;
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
public class ConsultaController implements ConsultaIController {

    @NonNull
    private final ConsultaIService service;

    @Override
    public Consulta save(Consulta consulta) {
        return service.save(consulta);
    }

    @Override
    public Consulta update(Consulta consulta) {
        return service.update(consulta);
    }

    @Override
    public void delete(Consulta consulta) {
        service.delete(consulta);
    }

    @Override
    public List<Consulta> findAll() {
        return service.findAll();
    }
}