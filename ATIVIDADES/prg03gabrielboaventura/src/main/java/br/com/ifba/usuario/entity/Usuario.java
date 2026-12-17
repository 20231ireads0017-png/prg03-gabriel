/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.paciente.entity.Paciente;
import br.com.ifba.usuario.interfaces.Autenticavel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author gabri
 */
@Entity
@Table(name = "usuarios")
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Usuario extends PersistenceEntity implements Autenticavel {

    @Column(nullable = false)
    @Getter
    @Setter
    private String nome;

    // O e-mail identifica o usuário no sistema
    @Column(nullable = false, unique = true)
    @Getter
    @Setter
    @EqualsAndHashCode.Include
    private String email;

    @Column(nullable = false)
    @Getter
    @Setter
    private String senha;

    @Column(length = 20)
    @Getter
    @Setter
    private String telefone;

    // Relacionamento entre usuário e paciente
    @OneToOne
    @JoinColumn(name = "paciente_id", unique = true)
    @Getter
    @Setter
    private Paciente paciente;

    public Usuario(String nome, String email, String senha) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public boolean autenticar(String email, String senha) {
        return this.email.equals(email) && this.senha.equals(senha);
    }
}
