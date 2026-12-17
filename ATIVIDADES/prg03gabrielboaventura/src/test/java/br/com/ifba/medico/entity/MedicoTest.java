/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.medico.entity;

import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gabri
 */
public class MedicoTest {

    private Especialidade criarEspecialidade() {
        return new Especialidade(
                "Cardiologia",
                "Cuidados com o coração"
        );
    }

    private UnidadeSaude criarUnidade() {
        return new UnidadeSaude(
                "UBS Central",
                "1234567",
                "Rua Central, 100",
                "74999999999"
        );
    }

    @Test
    public void deveCriarMedicoComConstrutor() {
        Especialidade especialidade = criarEspecialidade();
        UnidadeSaude unidade = criarUnidade();

        Medico medico = new Medico(
                "João Silva",
                "CRM-BA 12345",
                "74999999999",
                especialidade,
                unidade
        );

        assertEquals("João Silva", medico.getNome());
        assertEquals("CRM-BA 12345", medico.getCrm());
        assertEquals("74999999999", medico.getTelefone());
        assertSame(especialidade, medico.getEspecialidade());
        assertSame(unidade, medico.getUnidadeSaude());
        assertEquals(20, medico.getLimiteAtendimentosDiarios());
    }

    @Test
    public void deveCriarMedicoComConstrutorCompleto() {
        Especialidade especialidade = criarEspecialidade();
        UnidadeSaude unidade = criarUnidade();

        Medico medico = new Medico(
                "João Silva",
                "CRM-BA 12345",
                "74999999999",
                especialidade,
                unidade,
                15
        );

        assertEquals("João Silva", medico.getNome());
        assertEquals("CRM-BA 12345", medico.getCrm());
        assertEquals("74999999999", medico.getTelefone());
        assertSame(especialidade, medico.getEspecialidade());
        assertSame(unidade, medico.getUnidadeSaude());
        assertEquals(15, medico.getLimiteAtendimentosDiarios());
    }

    @Test
    public void deveCriarMedicoComConstrutorVazio() {
        Medico medico = new Medico();

        assertNull(medico.getId());
        assertNull(medico.getNome());
        assertNull(medico.getCrm());
        assertNull(medico.getTelefone());
        assertNull(medico.getEspecialidade());
        assertNull(medico.getUnidadeSaude());
        assertEquals(20, medico.getLimiteAtendimentosDiarios());
    }

    @Test
    public void deveAlterarDadosDoMedico() {
        Medico medico = new Medico();

        medico.setNome("Maria Santos");
        medico.setCrm("CRM-BA 54321");
        medico.setTelefone("74888888888");

        assertEquals("Maria Santos", medico.getNome());
        assertEquals("CRM-BA 54321", medico.getCrm());
        assertEquals("74888888888", medico.getTelefone());
    }

    @Test
    public void deveHerdarIdentificador() {
        Medico medico = new Medico();

        IdTestUtil.atribuirId(medico, 1L);

        assertEquals(1L, medico.getId());
    }

    @Test
    public void deveAssociarEspecialidade() {
        Medico medico = new Medico();
        Especialidade especialidade = criarEspecialidade();

        medico.setEspecialidade(especialidade);

        assertSame(especialidade, medico.getEspecialidade());
    }

    @Test
    public void deveAlterarEspecialidade() {
        Medico medico = new Medico();

        medico.setEspecialidade(criarEspecialidade());

        Especialidade novaEspecialidade = new Especialidade(
                "Neurologia",
                "Sistema nervoso"
        );

        medico.setEspecialidade(novaEspecialidade);

        assertSame(novaEspecialidade, medico.getEspecialidade());
    }

    @Test
    public void deveAssociarUnidadeSaude() {
        Medico medico = new Medico();
        UnidadeSaude unidade = criarUnidade();

        medico.setUnidadeSaude(unidade);

        assertSame(unidade, medico.getUnidadeSaude());
    }

    @Test
    public void deveAlterarUnidadeSaude() {
        Medico medico = new Medico();

        medico.setUnidadeSaude(criarUnidade());

        UnidadeSaude novaUnidade = new UnidadeSaude(
                "UBS Norte",
                "7654321",
                "Rua Norte, 200",
                null
        );

        medico.setUnidadeSaude(novaUnidade);

        assertSame(novaUnidade, medico.getUnidadeSaude());
    }

    @Test
    public void devePossuirLimiteDiarioPadrao() {
        Medico medico = new Medico();

        assertEquals(20, medico.getLimiteAtendimentosDiarios());
    }

    @Test
    public void deveAlterarLimiteDiario() {
        Medico medico = new Medico();

        medico.setLimiteAtendimentosDiarios(10);

        assertEquals(10, medico.getLimiteAtendimentosDiarios());
    }

    @Test
    public void devePermitirTelefoneNulo() {
        Medico medico = new Medico();

        medico.setTelefone(null);

        assertNull(medico.getTelefone());
    }

    @Test
    public void deveRetornarNomeNoToString() {
        Medico medico = new Medico();

        medico.setNome("João Silva");

        assertEquals("João Silva", medico.toString());
    }
}