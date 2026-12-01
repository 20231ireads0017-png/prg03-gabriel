/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.infrastructure.test;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import java.lang.reflect.Field;

/**
 *
 * @author gabri
 */
public final class IdTestUtil {

    private IdTestUtil() {
    }

    // Simula a geração do identificador pelo banco de dados nos testes.
    public static void atribuirId(PersistenceEntity entidade, Long id) {
        try {
            Field campo = PersistenceEntity.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidade, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Não foi possível atribuir o ID durante o teste.", e);
        }
    }
}