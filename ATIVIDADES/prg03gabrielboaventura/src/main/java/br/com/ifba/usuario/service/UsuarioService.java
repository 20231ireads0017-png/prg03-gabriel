/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dao.UsuarioIDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.validar.ValidadorUsuario;
import java.util.List;
import java.util.Objects;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 *
 * @author gabri
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService implements UsuarioIService {

    @NonNull
    private final UsuarioIDao dao;

    @Override
    public Usuario save(Usuario usuario) {
        validarUsuario(usuario);

        if (dao.existsByEmail(usuario.getEmail())) {
            log.warn("Cadastro rejeitado: e-mail já cadastrado.");
            throw new IllegalArgumentException(
                    "Já existe um usuário com este e-mail.");
        }

        Usuario salvo = dao.save(usuario);
        log.info("Usuário cadastrado com sucesso.");

        return salvo;
    }

    @Override
    public Usuario update(Usuario usuario) {
        validarUsuario(usuario);

        // Verifica se o e-mail pertence a outro usuário.
        Usuario existente = dao.findByEmail(usuario.getEmail());

        if (existente != null
                && !Objects.equals(existente.getId(), usuario.getId())) {

            log.warn("Atualização rejeitada: e-mail já cadastrado.");
            throw new IllegalArgumentException(
                    "Já existe um usuário com este e-mail.");
        }

        Usuario atualizado = dao.save(usuario);
        log.info("Usuário atualizado com sucesso.");

        return atualizado;
    }

    @Override
    public void delete(Usuario usuario) {
        dao.delete(usuario);
        log.info("Operação de exclusão de usuário concluída.");
    }

    @Override
    public Usuario findById(Long id) {
        return dao.findById(id).orElse(null);
    }

    @Override
    public List<Usuario> findAll() {
        List<Usuario> usuarios = dao.findAll();
        log.debug("Quantidade de usuários encontrados: {}", usuarios.size());

        return usuarios;
    }

    @Override
    public Usuario findByEmail(String email) {
        return dao.findByEmail(email);
    }

    @Override
    public boolean autenticar(String email, String senha) {
        if (email == null || senha == null) {
            log.warn("Autenticação rejeitada: credenciais incompletas.");
            return false;
        }

        Usuario usuario = dao.findByEmail(email.trim());

        boolean autenticado = usuario != null
                && usuario.autenticar(email.trim(), senha);

        if (autenticado) {
            log.info("Autenticação realizada com sucesso.");
        } else {
            log.warn("Autenticação rejeitada: credenciais inválidas.");
        }

        return autenticado;
    }

    @Override
    public List<Usuario> pesquisar(String texto) {
        List<Usuario> resultado = dao.pesquisar(texto);
        log.debug("Pesquisa de usuários retornou {} registros.", resultado.size());

        return resultado;
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuário não pode ser nulo.");
        }

        if (usuario.getNome() == null
                || usuario.getNome().isBlank()
                || usuario.getEmail() == null
                || usuario.getEmail().isBlank()
                || usuario.getSenha() == null
                || usuario.getSenha().isBlank()) {

            throw new IllegalArgumentException(
                    "Preencha todos os campos.");
        }

        if (!ValidadorUsuario.senhaPossuiTamanhoMinimo(usuario.getSenha())) {
            throw new IllegalArgumentException(
                    "A senha deve possuir no mínimo 8 caracteres.");
        }

        if (ValidadorUsuario.contemPalavraProibida(usuario.getEmail())) {
            throw new IllegalArgumentException(
                    "Login contém palavra não permitida.");
        }
    }
}