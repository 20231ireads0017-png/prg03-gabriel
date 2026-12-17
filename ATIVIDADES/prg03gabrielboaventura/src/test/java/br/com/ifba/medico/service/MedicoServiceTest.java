/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.medico.service;

import br.com.ifba.medico.entity.Medico;
import br.com.ifba.medico.repository.MedicoRepository;
import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.especialidade.service.EspecialidadeIService;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.unidadesaude.service.UnidadeSaudeIService;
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
public class MedicoServiceTest {

    private MedicoRepository repository;
    private EspecialidadeIService especialidadeService;
    private UnidadeSaudeIService unidadeSaudeService;
    private MedicoIService service;

    private Especialidade especialidade;
    private UnidadeSaude unidade;

    @BeforeEach
    void preparar() {
        repository = mock(MedicoRepository.class);
        especialidadeService = mock(EspecialidadeIService.class);
        unidadeSaudeService = mock(UnidadeSaudeIService.class);

        service = new MedicoService(
                repository,
                especialidadeService,
                unidadeSaudeService
        );

        especialidade = new Especialidade(
                "Cardiologia", "Cuidados com o coração");

        IdTestUtil.atribuirId(especialidade, 1L);

        unidade = new UnidadeSaude(
                "UBS Central",
                "1234567",
                "Rua Central, 100",
                "74999999999"
        );

        IdTestUtil.atribuirId(unidade, 1L);

        when(especialidadeService.findById(1L))
                .thenReturn(especialidade);

        when(unidadeSaudeService.findById(1L))
                .thenReturn(unidade);
    }

    private Medico criarMedico() {
        return new Medico(
                "João Silva",
                "CRM-BA 12345",
                "74999999999",
                especialidade,
                unidade
        );
    }

    @Test
    void deveCadastrarMedico() {
        Medico medico = criarMedico();

        when(repository.save(medico)).thenReturn(medico);

        assertSame(medico, service.save(medico));

        verify(repository).save(medico);
        verify(especialidadeService).findById(1L);
        verify(unidadeSaudeService).findById(1L);
    }

    @Test
    void naoDeveCadastrarMedicoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));
    }

    @Test
    void naoDeveCadastrarMedicoSemNome() {
        Medico medico = criarMedico();
        medico.setNome("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarNomeMuitoLongo() {
        Medico medico = criarMedico();
        medico.setNome("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarMedicoSemCrm() {
        Medico medico = criarMedico();
        medico.setCrm("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarCrmMuitoLongo() {
        Medico medico = criarMedico();
        medico.setCrm("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarCrmDuplicado() {
        Medico medico = criarMedico();

        when(repository.existsByCrm("CRM-BA 12345"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void naoDeveCadastrarMedicoComId() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarTelefoneMuitoLongo() {
        Medico medico = criarMedico();
        medico.setTelefone("1".repeat(21));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void deveCadastrarMedicoSemTelefone() {
        Medico medico = criarMedico();
        medico.setTelefone(null);

        when(repository.save(medico)).thenReturn(medico);

        assertSame(medico, service.save(medico));
        assertNull(medico.getTelefone());
    }

    @Test
    void deveNormalizarDadosDoMedico() {
        Medico medico = criarMedico();

        medico.setNome(" João Silva ");
        medico.setCrm(" crm-ba 12345 ");
        medico.setTelefone(" 74999999999 ");

        when(repository.save(medico)).thenReturn(medico);

        Medico resultado = service.save(medico);

        assertEquals("João Silva", resultado.getNome());
        assertEquals("CRM-BA 12345", resultado.getCrm());
        assertEquals("74999999999", resultado.getTelefone());
    }

    @Test
    void naoDeveCadastrarMedicoSemEspecialidade() {
        Medico medico = criarMedico();
        medico.setEspecialidade(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarEspecialidadeSemId() {
        Medico medico = criarMedico();
        medico.setEspecialidade(new Especialidade());

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarEspecialidadeInexistente() {
        Medico medico = criarMedico();

        when(especialidadeService.findById(1L))
                .thenThrow(new IllegalArgumentException(
                        "Especialidade não encontrada."));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void naoDeveCadastrarMedicoSemUnidadeSaude() {
        Medico medico = criarMedico();
        medico.setUnidadeSaude(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarUnidadeSaudeSemId() {
        Medico medico = criarMedico();
        medico.setUnidadeSaude(new UnidadeSaude());

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarUnidadeSaudeInexistente() {
        Medico medico = criarMedico();

        when(unidadeSaudeService.findById(1L))
                .thenThrow(new IllegalArgumentException(
                        "Unidade de saúde não encontrada."));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void deveCadastrarMedicoComLimiteDiarioPadrao() {
        Medico medico = criarMedico();

        when(repository.save(medico)).thenReturn(medico);

        Medico resultado = service.save(medico);

        assertEquals(20, resultado.getLimiteAtendimentosDiarios());
    }

    @Test
    void deveCadastrarMedicoComLimiteDiarioPersonalizado() {
        Medico medico = criarMedico();
        medico.setLimiteAtendimentosDiarios(10);

        when(repository.save(medico)).thenReturn(medico);

        Medico resultado = service.save(medico);

        assertEquals(10, resultado.getLimiteAtendimentosDiarios());
    }

    @Test
    void naoDeveCadastrarLimiteDiarioNulo() {
        Medico medico = criarMedico();
        medico.setLimiteAtendimentosDiarios(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarLimiteDiarioZero() {
        Medico medico = criarMedico();
        medico.setLimiteAtendimentosDiarios(0);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void naoDeveCadastrarLimiteDiarioNegativo() {
        Medico medico = criarMedico();
        medico.setLimiteAtendimentosDiarios(-5);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(medico));
    }

    @Test
    void deveAtualizarMedico() {
        Medico existente = criarMedico();

        IdTestUtil.atribuirId(existente, 1L);

        Medico alterado = criarMedico();

        IdTestUtil.atribuirId(alterado, 1L);

        alterado.setNome("João Santos");
        alterado.setCrm("CRM-BA 54321");
        alterado.setTelefone("74888888888");
        alterado.setLimiteAtendimentosDiarios(15);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(repository.save(existente))
                .thenReturn(existente);

        Medico resultado = service.update(alterado);

        assertEquals("João Santos", resultado.getNome());
        assertEquals("CRM-BA 54321", resultado.getCrm());
        assertEquals("74888888888", resultado.getTelefone());
        assertEquals(15, resultado.getLimiteAtendimentosDiarios());
        assertSame(especialidade, resultado.getEspecialidade());
        assertSame(unidade, resultado.getUnidadeSaude());

        verify(repository).save(existente);
    }

    @Test
    void naoDeveAtualizarParaCrmDuplicado() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(medico));

        when(repository.existsByCrmAndIdNot("CRM-BA 12345", 1L))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(medico));

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void naoDeveAtualizarParaLimiteDiarioInvalido() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        medico.setLimiteAtendimentosDiarios(0);

        assertThrows(IllegalArgumentException.class,
                () -> service.update(medico));

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void deveBuscarMedicoPorId() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(medico));

        assertSame(medico, service.findById(1L));
    }

    @Test
    void naoDeveBuscarMedicoInexistente() {
        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.findById(1L));
    }

    @Test
    void naoDeveBuscarMedicoComIdNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findById(null));
    }

    @Test
    void deveBuscarMedicoPorCrm() {
        Medico medico = criarMedico();

        when(repository.findByCrm("CRM-BA 12345"))
                .thenReturn(medico);

        assertSame(medico,
                service.findByCrm(" crm-ba 12345 "));
    }

    @Test
    void naoDeveBuscarMedicoComCrmVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findByCrm(""));
    }

    @Test
    void deveListarMedicos() {
        when(repository.findAll())
                .thenReturn(List.of(criarMedico(), criarMedico()));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveListarMedicosPorEspecialidade() {
        Medico medico = criarMedico();

        when(repository.findByEspecialidadeId(1L))
                .thenReturn(List.of(medico));

        assertEquals(List.of(medico),
                service.findByEspecialidadeId(1L));

        verify(especialidadeService).findById(1L);
    }

    @Test
    void deveListarMedicosPorUnidadeSaude() {
        Medico medico = criarMedico();

        when(repository.findByUnidadeSaudeId(1L))
                .thenReturn(List.of(medico));

        assertEquals(List.of(medico),
                service.findByUnidadeSaudeId(1L));

        verify(unidadeSaudeService).findById(1L);
    }

    @Test
    void deveExcluirMedico() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(medico));

        service.delete(medico);

        verify(repository).delete(medico);
        verify(repository).flush();
    }

    @Test
    void naoDeveExcluirMedicoVinculado() {
        Medico medico = criarMedico();

        IdTestUtil.atribuirId(medico, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(medico));

        doThrow(new DataIntegrityViolationException("Médico vinculado"))
                .when(repository).flush();

        assertThrows(IllegalArgumentException.class,
                () -> service.delete(medico));
    }

    @Test
    void naoDeveExcluirMedicoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.delete(null));
    }
}