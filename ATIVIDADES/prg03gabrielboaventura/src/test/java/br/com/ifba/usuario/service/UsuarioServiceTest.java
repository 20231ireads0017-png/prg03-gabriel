/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.usuario.service;

/**
 *
 * @author gabri
 */

import br.com.ifba.infrastructure.test.IdTestUtil;
import br.com.ifba.usuario.dao.FakeUsuarioDao;
import br.com.ifba.usuario.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UsuarioServiceTest {

    private UsuarioIService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(new FakeUsuarioDao());
    }

    @Test
    void deveCadastrarUsuarioValido() {
        Usuario usuario = new Usuario(
                "Gabriel", "gabriel@email.com", "12345678");

        Usuario salvo = service.save(usuario);

        assertNotNull(salvo.getId());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void deveRejeitarSenhaCurta() {
        Usuario usuario = new Usuario(
                "Gabriel", "gabriel@email.com", "123");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(usuario));
    }

    @Test
    void deveRejeitarEmailComPalavraProibida() {
        Usuario usuario = new Usuario(
                "Gabriel", "admin@email.com", "12345678");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(usuario));
    }

    @Test
    void deveAutenticarUsuarioCorretamente() {
        service.save(new Usuario(
                "Gabriel", "gabriel@email.com", "12345678"));

        assertTrue(service.autenticar(
                "gabriel@email.com", "12345678"));

        assertFalse(service.autenticar(
                "gabriel@email.com", "senhaerrada"));
    }

    // Testes acrescentados após a revisão de código.
    @Test
    void deveRejeitarEmailComPalavraProibidaEmMaiusculas() {
        Usuario usuario = new Usuario(
                "Gabriel", "ADMIN@email.com", "12345678");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(usuario));

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void naoDeveAtualizarUsuarioComEmailDeOutroCadastro() {
        Usuario primeiro = service.save(new Usuario(
                "Gabriel", "gabriel@email.com", "12345678"));

        service.save(new Usuario(
                "Maria", "maria@email.com", "12345678"));

        Usuario alteracao = new Usuario(
                "Gabriel", "maria@email.com", "12345678");

        IdTestUtil.atribuirId(alteracao, primeiro.getId());

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(alteracao));

        assertEquals("Já existe um usuário com este e-mail.",
                erro.getMessage());

        assertEquals("gabriel@email.com",
                service.findById(primeiro.getId()).getEmail());

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveAtualizarUsuarioMantendoProprioEmail() {
        Usuario usuario = service.save(new Usuario(
                "Gabriel", "gabriel@email.com", "12345678"));

        Usuario alteracao = new Usuario(
                "Gabriel Souza", "gabriel@email.com", "12345678");

        IdTestUtil.atribuirId(alteracao, usuario.getId());

        Usuario atualizado = service.update(alteracao);

        assertEquals(usuario.getId(), atualizado.getId());
        assertEquals("Gabriel Souza", atualizado.getNome());
        assertEquals("gabriel@email.com", atualizado.getEmail());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void deveAtualizarUsuarioComEmailDisponivel() {
        Usuario usuario = service.save(new Usuario(
                "Gabriel", "gabriel@email.com", "12345678"));

        Usuario alteracao = new Usuario(
                "Gabriel", "gabriel.novo@email.com", "12345678");

        IdTestUtil.atribuirId(alteracao, usuario.getId());

        Usuario atualizado = service.update(alteracao);

        assertEquals(usuario.getId(), atualizado.getId());
        assertEquals("gabriel.novo@email.com", atualizado.getEmail());
        assertNull(service.findByEmail("gabriel@email.com"));
        assertEquals(1, service.findAll().size());
    }
}