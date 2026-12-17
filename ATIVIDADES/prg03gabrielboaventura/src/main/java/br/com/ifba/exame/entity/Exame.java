/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.exame.entity;

import br.com.ifba.atendimento.entity.Atendimento;
import br.com.ifba.paciente.entity.Paciente;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 *
 * @author gabri
 */
@Entity
@Table(name = "exames")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Exame extends Atendimento {

    // Paciente responsável pelo exame
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    @Getter
    @Setter
    private Paciente paciente;

    // Unidade de saúde onde o exame será realizado
    @ManyToOne
    @JoinColumn(name = "unidade_saude_id")
    @Getter
    @Setter
    private UnidadeSaude unidadeSaude;

    public Exame(String especialidade, String data) {
        super(especialidade, data);
    }

    @Override
    public String getTipoAtendimento() {
        return "Exame";
    }
}
