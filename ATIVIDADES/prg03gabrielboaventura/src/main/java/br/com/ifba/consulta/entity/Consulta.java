/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.consulta.entity;

import br.com.ifba.atendimento.entity.Atendimento;
import br.com.ifba.medico.entity.Medico;
import br.com.ifba.paciente.entity.Paciente;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 *
 * @author gabri
 */
@Entity
@Table(name = "consultas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Consulta extends Atendimento {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Getter
    @Setter
    private StatusConsulta status = StatusConsulta.AGENDADA;

    // Várias consultas podem pertencer ao mesmo médico.
    @ManyToOne
    @JoinColumn(name = "medico_id")
    @Getter
    @Setter
    private Medico medico;

    // Várias consultas podem pertencer ao mesmo paciente.
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    @Getter
    @Setter
    private Paciente paciente;

    public Consulta(StatusConsulta status) {
        this.status = status;
    }

    public Consulta(String especialidade, String data) {
        super(especialidade, data);
    }

    @Override
    public String getTipoAtendimento() {
        return "Consulta";
    }
}