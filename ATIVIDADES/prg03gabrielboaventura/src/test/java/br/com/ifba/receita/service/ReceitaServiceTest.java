/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.receita.service;

import br.com.ifba.receita.entity.Receita;
import br.com.ifba.receita.repository.ReceitaRepository;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.repository.ConsultaRepository;
import br.com.ifba.infrastructure.test.IdTestUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 *
 * @author gabri
 */
public class ReceitaServiceTest {

    private ReceitaRepository repository;
    private ConsultaRepository consultaRepository;
    private ReceitaIService service;
    private Consulta consulta;

    @BeforeEach
    void preparar() {
        repository = mock(ReceitaRepository.class);
        consultaRepository = mock(ConsultaRepository.class);

        service = new ReceitaService(
                repository,
                consultaRepository
        );

        consulta = new Consulta(
                "Cardiologia", "20/12/2026");

        IdTestUtil.atribuirId(consulta, 1L);

        when(consultaRepository.findById(1L))
                .thenReturn(Optional.of(consulta));

        when(consultaRepository.existsById(1L))
                .thenReturn(true);
    }

    private Receita criarReceita() {
        return new Receita(
                "Paracetamol",
                "500 mg",
                "Conforme orientação médica",
                LocalDate.now(),
                consulta
        );
    }

    @Test
    void deveCadastrarReceita() {
        Receita receita = criarReceita();

        when(repository.save(receita)).thenReturn(receita);

        assertSame(receita, service.save(receita));

        verify(repository).save(receita);
        verify(consultaRepository).findById(1L);
    }

    @Test
    void naoDeveCadastrarReceitaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.save(null));
    }

    @Test
    void naoDeveCadastrarReceitaComId() {
        Receita receita = criarReceita();

        IdTestUtil.atribuirId(receita, 1L);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaSemMedicamento() {
        Receita receita = criarReceita();
        receita.setMedicamento("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarMedicamentoMuitoLongo() {
        Receita receita = criarReceita();
        receita.setMedicamento("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaSemDosagem() {
        Receita receita = criarReceita();
        receita.setDosagem("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarDosagemMuitoLonga() {
        Receita receita = criarReceita();
        receita.setDosagem("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaSemInstrucoes() {
        Receita receita = criarReceita();
        receita.setInstrucoes("");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarInstrucoesMuitoLongas() {
        Receita receita = criarReceita();
        receita.setInstrucoes("A".repeat(256));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaSemDataEmissao() {
        Receita receita = criarReceita();
        receita.setDataEmissao(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaComDataFutura() {
        Receita receita = criarReceita();
        receita.setDataEmissao(LocalDate.now().plusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));

        verify(repository, never()).save(any(Receita.class));
    }

    @Test
    void deveCadastrarReceitaComDataAnterior() {
        Receita receita = criarReceita();
        receita.setDataEmissao(LocalDate.now().minusDays(1));

        when(repository.save(receita)).thenReturn(receita);

        assertSame(receita, service.save(receita));
    }

    @Test
    void naoDeveCadastrarReceitaSemConsulta() {
        Receita receita = criarReceita();
        receita.setConsulta(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarConsultaSemId() {
        Receita receita = criarReceita();

        receita.setConsulta(new Consulta(
                "Cardiologia", "20/12/2026"));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));
    }

    @Test
    void naoDeveCadastrarConsultaInexistente() {
        Receita receita = criarReceita();

        when(consultaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.save(receita));

        verify(repository, never()).save(any(Receita.class));
    }

    @Test
    void deveRemoverEspacosDosDados() {
        Receita receita = criarReceita();

        receita.setMedicamento(" Paracetamol ");
        receita.setDosagem(" 500 mg ");
        receita.setInstrucoes(" Conforme orientação médica ");

        when(repository.save(receita)).thenReturn(receita);

        Receita resultado = service.save(receita);

        assertEquals("Paracetamol", resultado.getMedicamento());
        assertEquals("500 mg", resultado.getDosagem());
        assertEquals("Conforme orientação médica",
                resultado.getInstrucoes());
    }

    @Test
    void deveAtualizarReceita() {
        Receita existente = criarReceita();

        IdTestUtil.atribuirId(existente, 1L);

        Receita alterada = criarReceita();

        IdTestUtil.atribuirId(alterada, 1L);

        alterada.setMedicamento("Dipirona");
        alterada.setDosagem("1 g");
        alterada.setInstrucoes("Novas instruções");
        alterada.setDataEmissao(LocalDate.now().minusDays(1));

        Consulta novaConsulta = new Consulta(
                "Neurologia", "21/12/2026");

        IdTestUtil.atribuirId(novaConsulta, 2L);

        alterada.setConsulta(novaConsulta);

        when(consultaRepository.findById(2L))
                .thenReturn(Optional.of(novaConsulta));

        when(consultaRepository.existsById(2L))
                .thenReturn(true);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(repository.save(existente))
                .thenReturn(existente);

        Receita resultado = service.update(alterada);

        assertEquals("Dipirona", resultado.getMedicamento());
        assertEquals("1 g", resultado.getDosagem());
        assertEquals("Novas instruções", resultado.getInstrucoes());
        assertEquals(alterada.getDataEmissao(),
                resultado.getDataEmissao());
        assertSame(novaConsulta, resultado.getConsulta());

        verify(repository).save(existente);
    }

    @Test
    void naoDeveAtualizarReceitaInexistente() {
        Receita receita = criarReceita();

        IdTestUtil.atribuirId(receita, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.update(receita));

        verify(repository, never()).save(any(Receita.class));
    }

    @Test
    void naoDeveAtualizarReceitaSemId() {
        Receita receita = criarReceita();

        assertThrows(IllegalArgumentException.class,
                () -> service.update(receita));
    }

    @Test
    void deveBuscarReceitaPorId() {
        Receita receita = criarReceita();

        IdTestUtil.atribuirId(receita, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(receita));

        assertSame(receita, service.findById(1L));
    }

    @Test
    void naoDeveBuscarReceitaInexistente() {
        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.findById(1L));
    }

    @Test
    void naoDeveBuscarReceitaComIdNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findById(null));
    }

    @Test
    void deveListarReceitas() {
        when(repository.findAll())
                .thenReturn(List.of(criarReceita(), criarReceita()));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveListarReceitasPorConsulta() {
        Receita receita = criarReceita();

        when(repository.findByConsultaId(1L))
                .thenReturn(List.of(receita));

        assertEquals(List.of(receita),
                service.findByConsultaId(1L));

        verify(consultaRepository).existsById(1L);
    }

    @Test
    void naoDeveBuscarReceitasDeConsultaInexistente() {
        when(consultaRepository.existsById(2L))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.findByConsultaId(2L));
    }

    @Test
    void naoDeveBuscarReceitasComConsultaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findByConsultaId(null));
    }

    @Test
    void deveBuscarReceitasPorMedicamento() {
        Receita receita = criarReceita();

        when(repository.findByMedicamentoContainingIgnoreCase(
                "Paracetamol"))
                .thenReturn(List.of(receita));

        assertEquals(List.of(receita),
                service.findByMedicamento(" Paracetamol "));
    }

    @Test
    void naoDeveBuscarReceitasComMedicamentoVazio() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findByMedicamento(""));
    }

    @Test
    void deveBuscarReceitasPorDataEmissao() {
        Receita receita = criarReceita();
        LocalDate data = receita.getDataEmissao();

        when(repository.findByDataEmissao(data))
                .thenReturn(List.of(receita));

        assertEquals(List.of(receita),
                service.findByDataEmissao(data));
    }

    @Test
    void naoDeveBuscarReceitasComDataNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findByDataEmissao(null));
    }

    @Test
    void deveExcluirReceita() {
        Receita receita = criarReceita();

        IdTestUtil.atribuirId(receita, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(receita));

        service.delete(receita);

        verify(repository).delete(receita);
    }

    @Test
    void naoDeveExcluirReceitaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.delete(null));
    }

    @Test
    void naoDeveExcluirReceitaInexistente() {
        Receita receita = criarReceita();

        IdTestUtil.atribuirId(receita, 1L);

        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.delete(receita));

        verify(repository, never()).delete(any(Receita.class));
    }
}