/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.integration;

import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.entity.StatusConsulta;
import br.com.ifba.consulta.repository.ConsultaRepository;
import br.com.ifba.consulta.service.ConsultaService;
import br.com.ifba.exame.entity.Exame;
import br.com.ifba.exame.repository.ExameRepository;
import br.com.ifba.exame.service.ExameService;
import br.com.ifba.paciente.entity.Paciente;
import br.com.ifba.paciente.repository.PacienteRepository;
import br.com.ifba.paciente.service.PacienteService;
import com.mycompany.prg03gabrielboaventura.ProjetoApplication;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.medico.entity.Medico;
import br.com.ifba.receita.entity.Receita;
import java.time.LocalDate;

/**
 *
 * @author gabri
 */
public class PersistenciaRepositoryTest {

    private static ConfigurableApplicationContext context;
    private static TransactionTemplate transaction;
    private static EntityManager entityManager;

    private static PacienteRepository pacienteRepository;
    private static ConsultaRepository consultaRepository;
    private static ExameRepository exameRepository;

    private static PacienteService pacienteService;
    private static ConsultaService consultaService;
    private static ExameService exameService;

    @BeforeAll
    public static void configurar() {
        context = new SpringApplicationBuilder(ProjetoApplication.class)
                .headless(true)
                .lazyInitialization(true)
                .run();

        pacienteRepository = context.getBean(PacienteRepository.class);
        consultaRepository = context.getBean(ConsultaRepository.class);
        exameRepository = context.getBean(ExameRepository.class);

        pacienteService = context.getBean(PacienteService.class);
        consultaService = context.getBean(ConsultaService.class);
        exameService = context.getBean(ExameService.class);

        transaction = new TransactionTemplate(
                context.getBean(PlatformTransactionManager.class));

        entityManager = SharedEntityManagerCreator
                .createSharedEntityManager(
                        context.getBean(EntityManagerFactory.class));
    }

    @AfterAll
    public static void finalizar() {
        if (context != null) {
            context.close();
        }
    }

    // Sincroniza as alterações com o banco e limpa o contexto JPA.
    private void sincronizarBanco() {
        entityManager.flush();
        entityManager.clear();
    }

    // Verifica as operações de persistência de pacientes.
    @Test
    public void devePersistirPaciente() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            String cartaoSus = UUID.randomUUID().toString();

            Paciente paciente = pacienteService.save(
                    new Paciente("Paciente Teste", cartaoSus));

            assertNotNull(paciente.getId());

            sincronizarBanco();

            assertTrue(
                    pacienteRepository.existsByCartaoSus(cartaoSus));

            Paciente encontrado
                    = pacienteService.findByCartaoSus(cartaoSus);

            assertNotNull(encontrado);
            assertEquals("Paciente Teste", encontrado.getNome());

            // Verifica a regra de cartão SUS único.
            assertThrows(IllegalArgumentException.class, ()
                    -> pacienteService.save(
                            new Paciente("Outro Paciente", cartaoSus)));

            encontrado.setNome("Paciente Atualizado");
            pacienteService.update(encontrado);

            sincronizarBanco();

            Paciente atualizado
                    = pacienteService.findByCartaoSus(cartaoSus);

            assertEquals("Paciente Atualizado", atualizado.getNome());

            pacienteService.delete(atualizado);

            sincronizarBanco();

            assertFalse(
                    pacienteRepository.existsByCartaoSus(cartaoSus));
        });
    }

    // Verifica as operações de persistência de consultas.
    @Test
    public void devePersistirConsulta() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Consulta consulta = consultaService.save(
                    new Consulta("Cardiologia", "25/11/2026"));

            Long id = consulta.getId();

            assertNotNull(id);

            sincronizarBanco();

            assertTrue(consultaRepository.existsById(id));

            Consulta encontrada = consultaRepository.findById(id)
                    .orElseThrow();

            assertEquals("Cardiologia",
                    encontrada.getEspecialidade());

            assertEquals(StatusConsulta.AGENDADA,
                    encontrada.getStatus());

            encontrada.setStatus(StatusConsulta.REALIZADA);
            consultaService.update(encontrada);

            sincronizarBanco();

            Consulta atualizada = consultaRepository.findById(id)
                    .orElseThrow();

            assertEquals(StatusConsulta.REALIZADA,
                    atualizada.getStatus());

            consultaService.delete(atualizada);

            sincronizarBanco();

            assertFalse(consultaRepository.existsById(id));
        });
    }

    // Verifica as operações de persistência de exames.
    @Test
    public void devePersistirExame() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Exame exame = exameService.save(
                    new Exame("Hemograma", "25/11/2026"));

            Long id = exame.getId();

            assertNotNull(id);

            sincronizarBanco();

            assertTrue(exameRepository.existsById(id));

            Exame encontrado = exameRepository.findById(id)
                    .orElseThrow();

            assertEquals("Hemograma",
                    encontrado.getEspecialidade());

            encontrado.setData("26/11/2026");
            exameService.update(encontrado);

            sincronizarBanco();

            Exame atualizado = exameRepository.findById(id)
                    .orElseThrow();

            assertEquals("26/11/2026", atualizado.getData());

            exameService.delete(atualizado);

            sincronizarBanco();

            assertFalse(exameRepository.existsById(id));
        });
    }

    // Verifica o relacionamento bidirecional entre paciente e consulta.
    @Test
    public void devePersistirRelacionamentoPacienteConsulta() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            String cartaoSus = UUID.randomUUID().toString();

            // Persiste primeiro o paciente.
            Paciente paciente = pacienteService.save(
                    new Paciente("Paciente Teste", cartaoSus));

            assertNotNull(paciente.getId());

            // Cria a consulta e estabelece o relacionamento.
            Consulta consulta = new Consulta(
                    "Clínica Geral", "25/11/2026");

            paciente.adicionarConsulta(consulta);

            // Persiste a consulta vinculada ao paciente.
            Consulta salva = consultaService.save(consulta);

            assertNotNull(salva.getId());

            sincronizarBanco();

            Paciente encontrado
                    = pacienteService.findByCartaoSus(cartaoSus);

            assertNotNull(encontrado);
            assertEquals(1, encontrado.getConsultas().size());

            assertEquals(salva.getId(),
                    encontrado.getConsultas().get(0).getId());

            // Verifica o relacionamento no sentido inverso.
            Consulta consultaEncontrada
                    = consultaRepository.findById(salva.getId())
                            .orElseThrow();

            assertNotNull(consultaEncontrada.getPaciente());

            assertEquals(encontrado.getId(),
                    consultaEncontrada.getPaciente().getId());

            // Verifica se a atualização preserva o relacionamento.
            encontrado.setNome("Paciente Atualizado");
            pacienteService.update(encontrado);

            sincronizarBanco();

            Paciente atualizado
                    = pacienteService.findByCartaoSus(cartaoSus);

            assertEquals("Paciente Atualizado",
                    atualizado.getNome());

            assertEquals(1, atualizado.getConsultas().size());

            assertEquals(salva.getId(),
                    atualizado.getConsultas().get(0).getId());
        });
    }

    private Especialidade persistirEspecialidade() {
        Especialidade especialidade = new Especialidade(
                "Especialidade " + UUID.randomUUID(),
                "Especialidade para teste"
        );

        entityManager.persist(especialidade);

        return especialidade;
    }

    private UnidadeSaude persistirUnidadeSaude() {
        String cnes = String.valueOf(
                java.util.concurrent.ThreadLocalRandom.current()
                        .nextInt(1000000, 10000000));

        UnidadeSaude unidade = new UnidadeSaude(
                "UBS Teste",
                cnes,
                "Rua Teste, 100",
                "74999999999"
        );

        entityManager.persist(unidade);

        return unidade;
    }

    private Medico persistirMedico() {
        Medico medico = new Medico(
                "Médico Teste",
                UUID.randomUUID().toString(),
                "74999999999",
                persistirEspecialidade(),
                persistirUnidadeSaude()
        );

        entityManager.persist(medico);

        return medico;
    }

    @Test
    public void devePersistirEspecialidade() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Especialidade especialidade = persistirEspecialidade();

            sincronizarBanco();

            Especialidade encontrada = entityManager.find(
                    Especialidade.class, especialidade.getId());

            assertNotNull(encontrada);
            assertEquals(especialidade.getNome(),
                    encontrada.getNome());
            assertEquals("Especialidade para teste",
                    encontrada.getDescricao());
        });
    }

    @Test
    public void devePersistirUnidadeSaude() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            UnidadeSaude unidade = persistirUnidadeSaude();

            sincronizarBanco();

            UnidadeSaude encontrada = entityManager.find(
                    UnidadeSaude.class, unidade.getId());

            assertNotNull(encontrada);
            assertEquals("UBS Teste", encontrada.getNome());
            assertEquals(unidade.getCnes(), encontrada.getCnes());
            assertEquals("Rua Teste, 100",
                    encontrada.getEndereco());
        });
    }

    @Test
    public void devePersistirMedico() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Medico medico = persistirMedico();

            sincronizarBanco();

            Medico encontrado = entityManager.find(
                    Medico.class, medico.getId());

            assertNotNull(encontrado);
            assertEquals("Médico Teste", encontrado.getNome());
            assertEquals(medico.getCrm(), encontrado.getCrm());
            assertEquals(20,
                    encontrado.getLimiteAtendimentosDiarios());
        });
    }

    @Test
    public void devePersistirRelacionamentoMedicoEspecialidade() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Medico medico = persistirMedico();

            Long especialidadeId
                    = medico.getEspecialidade().getId();

            sincronizarBanco();

            Medico encontrado = entityManager.find(
                    Medico.class, medico.getId());

            assertNotNull(encontrado.getEspecialidade());

            assertEquals(especialidadeId,
                    encontrado.getEspecialidade().getId());
        });
    }

    @Test
    public void devePersistirRelacionamentoMedicoUnidadeSaude() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Medico medico = persistirMedico();

            Long unidadeId = medico.getUnidadeSaude().getId();

            sincronizarBanco();

            Medico encontrado = entityManager.find(
                    Medico.class, medico.getId());

            assertNotNull(encontrado.getUnidadeSaude());

            assertEquals(unidadeId,
                    encontrado.getUnidadeSaude().getId());
        });
    }

    @Test
    public void devePersistirRelacionamentoConsultaMedico() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Medico medico = persistirMedico();

            Consulta consulta = new Consulta(
                    medico.getEspecialidade().getNome(),
                    "20/12/2026"
            );

            consulta.setMedico(medico);

            entityManager.persist(consulta);

            sincronizarBanco();

            Consulta encontrada = entityManager.find(
                    Consulta.class, consulta.getId());

            assertNotNull(encontrada.getMedico());

            assertEquals(medico.getId(),
                    encontrada.getMedico().getId());
        });
    }

    @Test
    public void devePersistirRelacionamentoExameUnidadeSaude() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            UnidadeSaude unidade = persistirUnidadeSaude();

            Exame exame = new Exame(
                    "Hemograma", "20/12/2026");

            exame.setUnidadeSaude(unidade);

            entityManager.persist(exame);

            sincronizarBanco();

            Exame encontrado = entityManager.find(
                    Exame.class, exame.getId());

            assertNotNull(encontrado.getUnidadeSaude());

            assertEquals(unidade.getId(),
                    encontrado.getUnidadeSaude().getId());
        });
    }

    @Test
    public void devePersistirRelacionamentoExamePaciente() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Paciente paciente = pacienteService.save(
                    new Paciente(
                            "Paciente Teste",
                            UUID.randomUUID().toString()
                    )
            );

            Exame exame = new Exame(
                    "Hemograma", "20/12/2026");

            exame.setPaciente(paciente);

            entityManager.persist(exame);

            sincronizarBanco();

            Exame encontrado = entityManager.find(
                    Exame.class, exame.getId());

            assertNotNull(encontrado.getPaciente());

            assertEquals(paciente.getId(),
                    encontrado.getPaciente().getId());
        });
    }

    @Test
    public void devePersistirReceitaComConsulta() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Consulta consulta = new Consulta(
                    "Cardiologia", "20/12/2026");

            entityManager.persist(consulta);

            LocalDate data = LocalDate.now();

            Receita receita = new Receita(
                    "Paracetamol",
                    "500 mg",
                    "Instruções para teste",
                    data,
                    consulta
            );

            entityManager.persist(receita);

            sincronizarBanco();

            Receita encontrada = entityManager.find(
                    Receita.class, receita.getId());

            assertNotNull(encontrada);

            assertEquals("Paracetamol",
                    encontrada.getMedicamento());

            assertEquals("500 mg",
                    encontrada.getDosagem());

            assertEquals(data,
                    encontrada.getDataEmissao());

            assertNotNull(encontrada.getConsulta());

            assertEquals(consulta.getId(),
                    encontrada.getConsulta().getId());
        });
    }

    @Test
    public void devePersistirAlteracaoDoLimiteDiario() {
        transaction.executeWithoutResult(status -> {
            status.setRollbackOnly();

            Medico medico = persistirMedico();

            Long id = medico.getId();

            sincronizarBanco();

            Medico encontrado = entityManager.find(
                    Medico.class, id);

            encontrado.setLimiteAtendimentosDiarios(10);

            sincronizarBanco();

            Medico atualizado = entityManager.find(
                    Medico.class, id);

            assertEquals(10,
                    atualizado.getLimiteAtendimentosDiarios());
        });
    }
}
