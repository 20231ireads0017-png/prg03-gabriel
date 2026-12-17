/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.especialidade.entity;

import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gabri
 */
public class EspecialidadeTest {

    @Test
    public void deveCriarEspecialidadeComConstrutor() {
        Especialidade especialidade = new Especialidade(
                "Cardiologia",
                "Cuidados com o coração"
        );

        assertEquals("Cardiologia", especialidade.getNome());
        assertEquals("Cuidados com o coração",
                especialidade.getDescricao());
    }

    @Test
    public void deveCriarEspecialidadeComConstrutorVazio() {
        Especialidade especialidade = new Especialidade();

        assertNull(especialidade.getId());
        assertNull(especialidade.getNome());
        assertNull(especialidade.getDescricao());
    }

    @Test
    public void deveAlterarDadosDaEspecialidade() {
        Especialidade especialidade = new Especialidade();

        especialidade.setNome("Neurologia");
        especialidade.setDescricao("Sistema nervoso");

        assertEquals("Neurologia", especialidade.getNome());
        assertEquals("Sistema nervoso",
                especialidade.getDescricao());
    }

    @Test
    public void deveHerdarIdentificador() {
        Especialidade especialidade = new Especialidade();

        IdTestUtil.atribuirId(especialidade, 1L);

        assertEquals(1L, especialidade.getId());
    }

    @Test
    public void deveRetornarNomeNoToString() {
        Especialidade especialidade = new Especialidade(
                "Dermatologia",
                "Cuidados com a pele"
        );

        assertEquals("Dermatologia", especialidade.toString());
    }
}