/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.receita.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.consulta.entity.Consulta;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 *
 * @author gabri
 */
@Entity
@Table(name = "receitas")
@NoArgsConstructor
@AllArgsConstructor
public class Receita extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false)
    private String medicamento;

    @Getter
    @Setter
    @Column(nullable = false)
    private String dosagem;

    @Getter
    @Setter
    @Column(nullable = false)
    private String instrucoes;

    @Getter
    @Setter
    @Column(name = "data_emissao", nullable = false)
    private LocalDate dataEmissao;

    @Getter
    @Setter
    @ManyToOne
    @JoinColumn(name = "consulta_id", nullable = false)
    private Consulta consulta;
}