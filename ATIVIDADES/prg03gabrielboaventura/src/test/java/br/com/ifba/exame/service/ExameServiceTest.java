/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.exame.service;

/**
 *
 * @author gabri
 */

import br.com.ifba.exame.dao.FakeExameDao;
import br.com.ifba.exame.entity.Exame;
import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ExameServiceTest {

    private ExameIService service;

    @BeforeEach
    void preparar() {
        service = new ExameService(new FakeExameDao());
    }

    @Test
    void deveCadastrarExame() {
        Exame exame = new Exame("Radiologia", "20/11/2026");

        service.save(exame);

        assertEquals(1, service.findAll().size());
        assertSame(exame, service.findAll().get(0));
    }

    @Test
    void naoDeveCadastrarExameSemEspecialidade() {
        Exame exame = new Exame("", "20/11/2026");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(exame));
    }

    @Test
    void naoDeveCadastrarExameSemData() {
        Exame exame = new Exame("Radiologia", "");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(exame));
    }

    @Test
    void deveAtualizarExame() {
        Exame exame = new Exame("Radiologia", "20/11/2026");
        service.save(exame);

        exame.setData("25/11/2026");
        service.update(exame);

        assertEquals("25/11/2026", service.findAll().get(0).getData());
    }

    @Test
    void deveExcluirExame() {
        Exame exame = new Exame("Radiologia", "20/11/2026");
        service.save(exame);

        service.delete(exame);

        assertTrue(service.findAll().isEmpty());
    }

    // Testes acrescentados após a revisão de código.
    @Test
    void naoDeveCadastrarExameComDataInvalida() {
        Exame exame = new Exame("Radiologia", "31/04/2026");

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(exame));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void naoDeveAtualizarExameComDataInvalida() {
        Exame exame = new Exame("Radiologia", "20/11/2026");
        service.save(exame);

        Exame alteracao = new Exame("Radiologia", "abc");

        IdTestUtil.atribuirId(alteracao, exame.getId());

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(alteracao));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertEquals("20/11/2026",
                service.findAll().get(0).getData());
    }
}