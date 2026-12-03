/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.atendimento.validar;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gabri
 */
public class ValidadorAtendimentoTest {

    @Test
    void deveAceitarDataValida() {
        assertTrue(ValidadorAtendimento.dataValida("03/12/2026"));
    }

    @Test
    void deveAceitarDataEmAnoBissexto() {
        assertTrue(ValidadorAtendimento.dataValida("29/02/2028"));
    }

    @Test
    void deveRejeitarDataEmAnoNaoBissexto() {
        assertFalse(ValidadorAtendimento.dataValida("29/02/2026"));
    }

    @Test
    void deveRejeitarDiaInexistente() {
        assertFalse(ValidadorAtendimento.dataValida("31/04/2026"));
        assertFalse(ValidadorAtendimento.dataValida("32/01/2026"));
    }

    @Test
    void deveRejeitarMesInvalido() {
        assertFalse(ValidadorAtendimento.dataValida("15/13/2026"));
        assertFalse(ValidadorAtendimento.dataValida("15/00/2026"));
    }

    @Test
    void deveRejeitarFormatoIncorreto() {
        assertFalse(ValidadorAtendimento.dataValida("2026-12-03"));
        assertFalse(ValidadorAtendimento.dataValida("3/12/2026"));
        assertFalse(ValidadorAtendimento.dataValida("abc"));
    }

    @Test
    void deveRejeitarDataVaziaOuNula() {
        assertFalse(ValidadorAtendimento.dataValida(""));
        assertFalse(ValidadorAtendimento.dataValida(" "));
        assertFalse(ValidadorAtendimento.dataValida(null));
    }

    @Test
    void deveRejeitarAnoZero() {
        assertFalse(ValidadorAtendimento.dataValida("01/01/0000"));
    }
}