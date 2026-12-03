/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.atendimento.validar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 *
 * @author gabri
 */
public final class ValidadorAtendimento {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private ValidadorAtendimento() {
    }

    // Verifica se a data possui o formato correto e existe no calendário.
    public static boolean dataValida(String data) {
        if (data == null || !data.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) {
            return false;
        }

        try {
            LocalDate dataConvertida = LocalDate.parse(data, FORMATO_DATA);
            return dataConvertida.getYear() > 0;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}