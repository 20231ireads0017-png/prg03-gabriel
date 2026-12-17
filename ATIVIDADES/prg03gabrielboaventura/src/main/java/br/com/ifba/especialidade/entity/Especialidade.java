/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.especialidade.entity;

/**
 *
 * @author gabri
 */

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "especialidades")
@NoArgsConstructor
@AllArgsConstructor
public class Especialidade extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false, unique = true)
    private String nome;

    @Getter
    @Setter
    private String descricao;

    @Override
    public String toString() {
        return nome;
    }
}