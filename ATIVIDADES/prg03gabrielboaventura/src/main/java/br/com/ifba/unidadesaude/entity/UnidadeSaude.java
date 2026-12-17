/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.unidadesaude.entity;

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
@Table(name = "unidades_saude")
@NoArgsConstructor
@AllArgsConstructor
public class UnidadeSaude extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false)
    private String nome;

    @Getter
    @Setter
    @Column(nullable = false, unique = true, length = 7)
    private String cnes;

    @Getter
    @Setter
    @Column(nullable = false)
    private String endereco;

    @Getter
    @Setter
    @Column(length = 20)
    private String telefone;

    @Override
    public String toString() {
        return nome;
    }
}
