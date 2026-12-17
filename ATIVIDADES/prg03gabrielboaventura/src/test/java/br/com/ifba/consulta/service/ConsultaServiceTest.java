/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.service;

/**
 *
 * @author gabri
 */

import br.com.ifba.consulta.dao.FakeConsultaDao;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.entity.StatusConsulta;
import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.medico.entity.Medico;
import br.com.ifba.infrastructure.test.IdTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConsultaServiceTest {

    private ConsultaIService service;

    @BeforeEach
    void preparar() {
        service = new ConsultaService(new FakeConsultaDao());
    }

    @Test
    void deveCadastrarConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");

        service.save(consulta);

        assertEquals(1, service.findAll().size());
        assertSame(consulta, service.findAll().get(0));
    }

    @Test
    void naoDeveCadastrarConsultaSemEspecialidade() {
        Consulta consulta = new Consulta("", "20/11/2026");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(consulta));
    }

    @Test
    void naoDeveCadastrarConsultaSemData() {
        Consulta consulta = new Consulta("Cardiologia", "");

        assertThrows(IllegalArgumentException.class,
                () -> service.save(consulta));
    }

    @Test
    void deveAtualizarConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        consulta.setData("25/11/2026");
        service.update(consulta);

        assertEquals("25/11/2026", service.findAll().get(0).getData());
    }

    @Test
    void deveExcluirConsulta() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        service.delete(consulta);

        assertTrue(service.findAll().isEmpty());
    }

    // Testes acrescentados após a revisão de código.
    @Test
    void naoDeveCadastrarConsultaComDataInvalida() {
        Consulta consulta = new Consulta("Cardiologia", "31/02/2026");

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(consulta));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void naoDeveAtualizarConsultaComDataInvalida() {
        Consulta consulta = new Consulta("Cardiologia", "20/11/2026");
        service.save(consulta);

        Consulta alteracao = new Consulta("Cardiologia", "abc");

        IdTestUtil.atribuirId(alteracao, consulta.getId());

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(alteracao));

        assertEquals("Informe uma data válida no formato dd/MM/yyyy.",
                erro.getMessage());

        assertEquals("20/11/2026",
                service.findAll().get(0).getData());
    }

    // Testes acrescentados após a implementação
    // do limite diário de atendimentos médicos.

    private Medico criarMedico(Long id, Integer limite) {
        Medico medico = new Medico();

        medico.setNome("João Silva");
        medico.setCrm("CRM-BA 12345");
        medico.setEspecialidade(new Especialidade(
                "Cardiologia", "Cuidados com o coração"));
        medico.setLimiteAtendimentosDiarios(limite);

        IdTestUtil.atribuirId(medico, id);

        return medico;
    }

    private Consulta criarConsulta(Medico medico, String data) {
        Consulta consulta = new Consulta("Cardiologia", data);

        consulta.setMedico(medico);
        consulta.setStatus(StatusConsulta.AGENDADA);

        return consulta;
    }

    @Test
    void deveAgendarConsultaDentroDoLimite() {
        Medico medico = criarMedico(1L, 2);

        service.save(criarConsulta(medico, "20/12/2026"));
        service.save(criarConsulta(medico, "20/12/2026"));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void naoDeveAgendarConsultaAcimaDoLimite() {
        Medico medico = criarMedico(1L, 2);

        service.save(criarConsulta(medico, "20/12/2026"));
        service.save(criarConsulta(medico, "20/12/2026"));

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));

        assertEquals(
                "O médico João Silva atingiu o limite de 2 "
                + "atendimentos para o dia 20/12/2026.",
                erro.getMessage());

        assertEquals(2, service.findAll().size());
    }

    @Test
    void devePermitirAgendamentoEmOutraData() {
        Medico medico = criarMedico(1L, 1);

        service.save(criarConsulta(medico, "20/12/2026"));
        service.save(criarConsulta(medico, "21/12/2026"));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void devePermitirAgendamentoComOutroMedico() {
        Medico primeiro = criarMedico(1L, 1);
        Medico segundo = criarMedico(2L, 1);

        segundo.setNome("Maria Santos");
        segundo.setCrm("CRM-BA 54321");

        service.save(criarConsulta(primeiro, "20/12/2026"));
        service.save(criarConsulta(segundo, "20/12/2026"));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveDesconsiderarConsultasCanceladas() {
        Medico medico = criarMedico(1L, 1);

        Consulta cancelada = criarConsulta(medico, "20/12/2026");
        cancelada.setStatus(StatusConsulta.CANCELADA);

        service.save(cancelada);
        service.save(criarConsulta(medico, "20/12/2026"));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveLiberarVagaAposCancelamento() {
        Medico medico = criarMedico(1L, 1);

        Consulta consulta = service.save(
                criarConsulta(medico, "20/12/2026"));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));

        consulta.setStatus(StatusConsulta.CANCELADA);
        service.update(consulta);

        Consulta novaConsulta = service.save(
                criarConsulta(medico, "20/12/2026"));

        assertEquals(StatusConsulta.AGENDADA,
                novaConsulta.getStatus());

        assertEquals(2, service.findAll().size());
    }

    @Test
    void deveContabilizarConsultasRealizadas() {
        Medico medico = criarMedico(1L, 1);

        Consulta consulta = criarConsulta(medico, "20/12/2026");
        consulta.setStatus(StatusConsulta.REALIZADA);

        service.save(consulta);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void devePermitirAtualizacaoSemContabilizarPropriaConsulta() {
        Medico medico = criarMedico(1L, 1);

        Consulta consulta = service.save(
                criarConsulta(medico, "20/12/2026"));

        Consulta alteracao = criarConsulta(medico, "20/12/2026");

        IdTestUtil.atribuirId(alteracao, consulta.getId());

        assertDoesNotThrow(() -> service.update(alteracao));

        assertEquals(1, service.findAll().size());
    }

    @Test
    void naoDeveTransferirConsultaParaDataSemVagas() {
        Medico medico = criarMedico(1L, 1);

        service.save(criarConsulta(medico, "20/12/2026"));

        Consulta consulta = service.save(
                criarConsulta(medico, "21/12/2026"));

        Consulta alteracao = criarConsulta(medico, "20/12/2026");

        IdTestUtil.atribuirId(alteracao, consulta.getId());

        assertThrows(IllegalArgumentException.class,
                () -> service.update(alteracao));

        assertEquals("21/12/2026", consulta.getData());
    }

    @Test
    void naoDeveAgendarComLimiteDiarioNulo() {
        Medico medico = criarMedico(1L, null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void naoDeveAgendarComLimiteDiarioZero() {
        Medico medico = criarMedico(1L, 0);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void naoDeveAgendarComLimiteDiarioNegativo() {
        Medico medico = criarMedico(1L, -1);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void naoDeveAgendarComMedicoSemId() {
        Medico medico = new Medico();

        medico.setEspecialidade(new Especialidade(
                "Cardiologia", "Descrição"));

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void naoDeveAgendarComMedicoSemEspecialidade() {
        Medico medico = criarMedico(1L, 1);
        medico.setEspecialidade(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.save(
                        criarConsulta(medico, "20/12/2026")));
    }

    @Test
    void deveUtilizarEspecialidadeDoMedico() {
        Medico medico = criarMedico(1L, 1);

        Consulta consulta = new Consulta(
                "Neurologia", "20/12/2026");

        consulta.setMedico(medico);

        service.save(consulta);

        assertEquals("Cardiologia", consulta.getEspecialidade());
    }

    @Test
    void deveLiberarVagaAposExclusao() {
        Medico medico = criarMedico(1L, 1);

        Consulta consulta = service.save(
                criarConsulta(medico, "20/12/2026"));

        service.delete(consulta);

        assertDoesNotThrow(() -> service.save(
                criarConsulta(medico, "20/12/2026")));

        assertEquals(1, service.findAll().size());
    }
}