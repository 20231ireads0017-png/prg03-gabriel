/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.unidadesaude.service;

import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.unidadesaude.repository.UnidadeSaudeRepository;
import br.com.ifba.infrastructure.test.IdTestUtil;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 *
 * @author gabri
 */
public class UnidadeSaudeServiceTest {

    private UnidadeSaudeRepository repository;
    private UnidadeSaudeIService service;

    @BeforeEach
    void preparar() {
        repository = mock(UnidadeSaudeRepository.class);
        service = new UnidadeSaudeService(repository);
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
    void deveCadastrarUnidadeSaude() {
        UnidadeSaude unidade = criarUnidade();

        when(repository.save(unidade)).thenReturn(unidade);

        assertSame(unidade, service.save(unidade));

        verify(repository).save(unidade);
    }

    @Test
    void naoDeveCadastrarUnidadeNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));
    }

    @Test
    void naoDeveCadastrarUnidadeSemNome() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setNome("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarNomeMuitoLongo() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setNome("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarCnesInvalido() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setCnes("123");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarCnesComLetras() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setCnes("123ABCD");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarCnesDuplicado() {
        UnidadeSaude unidade = criarUnidade();

        when(repository.existsByCnes("1234567"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));

        verify(repository, never()).save(any(UnidadeSaude.class));
    }

    @Test
    void naoDeveCadastrarUnidadeSemEndereco() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setEndereco("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarEnderecoMuitoLongo() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setEndereco("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void naoDeveCadastrarTelefoneMuitoLongo() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setTelefone("1".repeat(21));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void deveCadastrarUnidadeSemTelefone() {
        UnidadeSaude unidade = criarUnidade();
        unidade.setTelefone(null);

        when(repository.save(unidade)).thenReturn(unidade);

        assertSame(unidade, service.save(unidade));
        assertNull(unidade.getTelefone());

        verify(repository).save(unidade);
    }

    @Test
    void naoDeveCadastrarUnidadeComId() {
        UnidadeSaude unidade = criarUnidade();

        IdTestUtil.atribuirId(unidade, 1L);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(unidade));
    }

    @Test
    void deveRemoverEspacosDosDados() {
        UnidadeSaude unidade = new UnidadeSaude(
                " UBS Central ",
                " 1234567 ",
                " Rua Central ",
                " 74999999999 "
        );

        when(repository.save(unidade)).thenReturn(unidade);

        UnidadeSaude resultado = service.save(unidade);

        assertEquals("UBS Central", resultado.getNome());
        assertEquals("1234567", resultado.getCnes());
        assertEquals("Rua Central", resultado.getEndereco());
        assertEquals("74999999999", resultado.getTelefone());
    }

    @Test
    void deveAtualizarUnidadeSaude() {
        UnidadeSaude existente = criarUnidade();

        IdTestUtil.atribuirId(existente, 1L);

        UnidadeSaude alterada = new UnidadeSaude(
                "UBS Nova",
                "7654321",
                "Rua Nova, 200",
                "74888888888"
        );

        IdTestUtil.atribuirId(alterada, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(repository.save(existente))
                .thenReturn(existente);

        UnidadeSaude resultado = service.update(alterada);

        assertEquals("UBS Nova", resultado.getNome());
        assertEquals("7654321", resultado.getCnes());
        assertEquals("Rua Nova, 200", resultado.getEndereco());
        assertEquals("74888888888", resultado.getTelefone());

        verify(repository).save(existente);
    }

    @Test
    void naoDeveAtualizarParaCnesDuplicado() {
        UnidadeSaude unidade = criarUnidade();

        IdTestUtil.atribuirId(unidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(repository.existsByCnesAndIdNot("1234567", 1L))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(unidade));

        verify(repository, never()).save(any(UnidadeSaude.class));
    }

    @Test
    void deveBuscarUnidadePorId() {
        UnidadeSaude unidade = criarUnidade();

        IdTestUtil.atribuirId(unidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(unidade));

        assertSame(unidade, service.findById(1L));
    }

    @Test
    void naoDeveBuscarUnidadeInexistente() {
        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.findById(1L));
    }

    @Test
    void naoDeveBuscarUnidadeComIdNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findById(null));
    }

    @Test
    void deveBuscarUnidadePorCnes() {
        UnidadeSaude unidade = criarUnidade();

        when(repository.findByCnes("1234567"))
                .thenReturn(unidade);

        assertSame(unidade, service.findByCnes("1234567"));
    }

    @Test
    void naoDeveBuscarUnidadeComCnesInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findByCnes("123"));
    }

    @Test
    void deveListarUnidadesSaude() {
        UnidadeSaude primeira = criarUnidade();

        UnidadeSaude segunda = new UnidadeSaude(
                "UBS Norte",
                "7654321",
                "Rua Norte, 200",
                null
        );

        when(repository.findAll())
                .thenReturn(List.of(primeira, segunda));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveExcluirUnidadeSaude() {
        UnidadeSaude unidade = criarUnidade();

        IdTestUtil.atribuirId(unidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(unidade));

        service.delete(unidade);

        verify(repository).delete(unidade);
        verify(repository).flush();
    }

    @Test
    void naoDeveExcluirUnidadeVinculada() {
        UnidadeSaude unidade = criarUnidade();

        IdTestUtil.atribuirId(unidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(unidade));

        doThrow(new DataIntegrityViolationException("Unidade vinculada"))
                .when(repository).flush();

        assertThrows(IllegalArgumentException.class,
                () -> service.delete(unidade));
    }

    @Test
    void naoDeveExcluirUnidadeNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.delete(null));
    }
}