/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.receita.entity;

import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.infrastructure.test.IdTestUtil;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gabri
 */
public class ReceitaTest {

    @Test
    public void deveCriarReceitaComConstrutor() {
        Consulta consulta = new Consulta(
                "Cardiologia", "20/12/2026");

        LocalDate data = LocalDate.now();

        Receita receita = new Receita(
                "Paracetamol",
                "500 mg",
                "Conforme orientação médica",
                data,
                consulta
        );

        assertEquals("Paracetamol", receita.getMedicamento());
        assertEquals("500 mg", receita.getDosagem());
        assertEquals("Conforme orientação médica",
                receita.getInstrucoes());
        assertEquals(data, receita.getDataEmissao());
        assertSame(consulta, receita.getConsulta());
    }

    @Test
    public void deveCriarReceitaComConstrutorVazio() {
        Receita receita = new Receita();

        assertNull(receita.getId());
        assertNull(receita.getMedicamento());
        assertNull(receita.getDosagem());
        assertNull(receita.getInstrucoes());
        assertNull(receita.getDataEmissao());
        assertNull(receita.getConsulta());
    }

    @Test
    public void deveAlterarDadosDaReceita() {
        Receita receita = new Receita();

        receita.setMedicamento("Dipirona");
        receita.setDosagem("1 g");
        receita.setInstrucoes("Novas instruções");

        assertEquals("Dipirona", receita.getMedicamento());
        assertEquals("1 g", receita.getDosagem());
        assertEquals("Novas instruções",
                receita.getInstrucoes());
    }

    @Test
    public void deveHerdarIdentificador() {
        Receita receita = new Receita();

        IdTestUtil.atribuirId(receita, 1L);

        assertEquals(1L, receita.getId());
    }

    @Test
    public void deveDefinirDataEmissao() {
        Receita receita = new Receita();
        LocalDate data = LocalDate.now();

        receita.setDataEmissao(data);

        assertEquals(data, receita.getDataEmissao());
    }

    @Test
    public void deveAlterarDataEmissao() {
        Receita receita = new Receita();

        receita.setDataEmissao(LocalDate.now());

        LocalDate novaData = LocalDate.now().minusDays(1);

        receita.setDataEmissao(novaData);

        assertEquals(novaData, receita.getDataEmissao());
    }

    @Test
    public void deveAssociarConsulta() {
        Receita receita = new Receita();

        Consulta consulta = new Consulta(
                "Cardiologia", "20/12/2026");

        IdTestUtil.atribuirId(consulta, 1L);

        receita.setConsulta(consulta);

        assertSame(consulta, receita.getConsulta());
        assertEquals(1L, receita.getConsulta().getId());
    }

    @Test
    public void deveAlterarConsultaAssociada() {
        Receita receita = new Receita();

        Consulta primeiraConsulta = new Consulta(
                "Cardiologia", "20/12/2026");

        IdTestUtil.atribuirId(primeiraConsulta, 1L);

        Consulta segundaConsulta = new Consulta(
                "Neurologia", "21/12/2026");

        IdTestUtil.atribuirId(segundaConsulta, 2L);

        receita.setConsulta(primeiraConsulta);
        receita.setConsulta(segundaConsulta);

        assertSame(segundaConsulta, receita.getConsulta());
        assertEquals(2L, receita.getConsulta().getId());
    }
}