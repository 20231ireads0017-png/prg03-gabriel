/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.especialidade.service;

import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.especialidade.repository.EspecialidadeRepository;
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
public class EspecialidadeServiceTest {

    private EspecialidadeRepository repository;
    private EspecialidadeIService service;

    @BeforeEach
    void preparar() {
        repository = mock(EspecialidadeRepository.class);
        service = new EspecialidadeService(repository);
    }

    @Test
    void deveCadastrarEspecialidade() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Cuidados com o coração");

        when(repository.save(especialidade)).thenReturn(especialidade);

        assertSame(especialidade, service.save(especialidade));

        verify(repository).save(especialidade);
    }

    @Test
    void naoDeveCadastrarEspecialidadeNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));
    }

    @Test
    void naoDeveCadastrarEspecialidadeSemNome() {
        Especialidade especialidade = new Especialidade("", "Descrição");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(especialidade));
    }

    @Test
    void naoDeveCadastrarEspecialidadeDuplicada() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        when(repository.existsByNome("Cardiologia")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(especialidade));

        verify(repository, never()).save(any(Especialidade.class));
    }

    @Test
    void naoDeveCadastrarEspecialidadeComId() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        IdTestUtil.atribuirId(especialidade, 1L);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(especialidade));
    }

    @Test
    void naoDeveCadastrarNomeMuitoLongo() {
        Especialidade especialidade =
                new Especialidade("A".repeat(256), "Descrição");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(especialidade));
    }

    @Test
    void naoDeveCadastrarDescricaoMuitoLonga() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(especialidade));
    }

    @Test
    void deveAtualizarEspecialidade() {
        Especialidade existente =
                new Especialidade("Cardiologia", "Descrição antiga");

        IdTestUtil.atribuirId(existente, 1L);

        Especialidade alterada =
                new Especialidade("Cardiologia", "Nova descrição");

        IdTestUtil.atribuirId(alterada, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(repository.save(existente)).thenReturn(existente);

        Especialidade resultado = service.update(alterada);

        assertEquals("Cardiologia", resultado.getNome());
        assertEquals("Nova descrição", resultado.getDescricao());

        verify(repository).save(existente);
    }

    @Test
    void naoDeveAtualizarParaNomeDuplicado() {
        Especialidade especialidade =
                new Especialidade("Neurologia", "Descrição");

        IdTestUtil.atribuirId(especialidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(especialidade));

        when(repository.existsByNomeAndIdNot("Neurologia", 1L))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(especialidade));
    }

    @Test
    void deveBuscarEspecialidadePorId() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        IdTestUtil.atribuirId(especialidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(especialidade));

        assertSame(especialidade, service.findById(1L));
    }

    @Test
    void naoDeveBuscarEspecialidadeInexistente() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.findById(1L));
    }

    @Test
    void deveBuscarEspecialidadePorNome() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        when(repository.findByNome("Cardiologia"))
                .thenReturn(especialidade);

        assertSame(especialidade, service.findByNome("Cardiologia"));
    }

    @Test
    void deveListarEspecialidades() {
        when(repository.findAll()).thenReturn(List.of(
                new Especialidade("Cardiologia", "Descrição"),
                new Especialidade("Neurologia", "Descrição")
        ));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveExcluirEspecialidade() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        IdTestUtil.atribuirId(especialidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(especialidade));

        service.delete(especialidade);

        verify(repository).delete(especialidade);
        verify(repository).flush();
    }

    @Test
    void naoDeveExcluirEspecialidadeVinculada() {
        Especialidade especialidade =
                new Especialidade("Cardiologia", "Descrição");

        IdTestUtil.atribuirId(especialidade, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(especialidade));

        doThrow(new DataIntegrityViolationException("Especialidade vinculada"))
                .when(repository).flush();

        assertThrows(IllegalArgumentException.class,
                () -> service.delete(especialidade));
    }
}