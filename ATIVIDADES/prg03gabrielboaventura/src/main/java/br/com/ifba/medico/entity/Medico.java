/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.medico.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 *
 * @author gabri
 */
@Entity
@Table(name = "medicos")
@NoArgsConstructor
@AllArgsConstructor
public class Medico extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false)
    private String nome;

    @Getter
    @Setter
    @Column(nullable = false, unique = true)
    private String crm;

    @Getter
    @Setter
    private String telefone;

    @Getter
    @Setter
    @ManyToOne
    @JoinColumn(name = "especialidade_id", nullable = false)
    private Especialidade especialidade;

    @Getter
    @Setter
    @ManyToOne
    @JoinColumn(name = "unidade_saude_id", nullable = false)
    private UnidadeSaude unidadeSaude;

    @Getter
    @Setter
    @Column(name = "limite_atendimentos_diarios", nullable = false)
    private Integer limiteAtendimentosDiarios = 20;

    public Medico(String nome, String crm, String telefone,
                  Especialidade especialidade, UnidadeSaude unidadeSaude) {
        this.nome = nome;
        this.crm = crm;
        this.telefone = telefone;
        this.especialidade = especialidade;
        this.unidadeSaude = unidadeSaude;
    }

    @Override
    public String toString() {
        return nome;
    }
}