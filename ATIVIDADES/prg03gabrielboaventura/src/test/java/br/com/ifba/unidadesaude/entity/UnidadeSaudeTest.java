/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.unidadesaude.entity;

import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gabri
 */
public class UnidadeSaudeTest {

    @Test
    public void deveCriarUnidadeComConstrutor() {
        UnidadeSaude unidade = new UnidadeSaude(
                "UBS Central",
                "1234567",
                "Rua Central, 100",
                "74999999999"
        );

        assertEquals("UBS Central", unidade.getNome());
        assertEquals("1234567", unidade.getCnes());
        assertEquals("Rua Central, 100", unidade.getEndereco());
        assertEquals("74999999999", unidade.getTelefone());
    }

    @Test
    public void deveCriarUnidadeComConstrutorVazio() {
        UnidadeSaude unidade = new UnidadeSaude();

        assertNull(unidade.getId());
        assertNull(unidade.getNome());
        assertNull(unidade.getCnes());
        assertNull(unidade.getEndereco());
        assertNull(unidade.getTelefone());
    }

    @Test
    public void deveAlterarDadosDaUnidade() {
        UnidadeSaude unidade = new UnidadeSaude();

        unidade.setNome("UBS Norte");
        unidade.setCnes("7654321");
        unidade.setEndereco("Rua Norte, 200");
        unidade.setTelefone("74888888888");

        assertEquals("UBS Norte", unidade.getNome());
        assertEquals("7654321", unidade.getCnes());
        assertEquals("Rua Norte, 200", unidade.getEndereco());
        assertEquals("74888888888", unidade.getTelefone());
    }

    @Test
    public void deveHerdarIdentificador() {
        UnidadeSaude unidade = new UnidadeSaude();

        IdTestUtil.atribuirId(unidade, 1L);

        assertEquals(1L, unidade.getId());
    }

    @Test
    public void devePermitirTelefoneNulo() {
        UnidadeSaude unidade = new UnidadeSaude(
                "UBS Central",
                "1234567",
                "Rua Central, 100",
                null
        );

        assertNull(unidade.getTelefone());
    }

    @Test
    public void deveRetornarNomeNoToString() {
        UnidadeSaude unidade = new UnidadeSaude(
                "UBS Central",
                "1234567",
                "Rua Central, 100",
                "74999999999"
        );

        assertEquals("UBS Central", unidade.toString());
    }
}