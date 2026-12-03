/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.service;

/**
 *
 * @author gabri
 */

import br.com.ifba.consulta.dao.FakeConsultaDao;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConsultaServiceTest {

    private ConsultaIService service;

    @BeforeEach
    void preparar() {
        service = new ConsultaService(new FakeConsultaDao());
    }

    @Test
    void deveCadastrarConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");

        service.save(consulta);

        assertEquals(1, service.findAll().size());
        assertSame(consulta, service.findAll().get(0));
    }

    @Test
    void naoDeveCadastrarConsultaSemEspecialidade() {
        Consulta consulta = new Consulta("", "20/11/2026");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(consulta));
    }

    @Test
    void naoDeveCadastrarConsultaSemData() {
        Consulta consulta = new Consulta("Cardiologia", "");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(consulta));
    }

    @Test
    void deveAtualizarConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        consulta.setData("25/11/2026");
        service.update(consulta);

        assertEquals("25/11/2026", service.findAll().get(0).getData());
    }

    @Test
    void deveExcluirConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        service.delete(consulta);

        assertTrue(service.findAll().isEmpty());
    }

    // Testes acrescentados após a revisão de código.
    @Test
    void naoDeveCadastrarConsultaComDataInvalida() {
        Consulta consulta = new Consulta("Cardiologia", "31/02/2026");

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(consulta));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void naoDeveAtualizarConsultaComDataInvalida() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        Consulta alteracao = new Consulta("Cardiologia", "abc");

        IdTestUtil.atribuirId(alteracao, consulta.getId());

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(alteracao));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertEquals("20/11/2026",
                service.findAll().get(0).getData());
    }
}