package controller;

import java.io.IOException;

import dto.UsuarioDTO;
import model.Usuario;
import model.Perfil;
import model.Empresa;

import persistence.UsuarioDAO;
import exception.DadoInvalidoException;
import util.Validador;

public class ControllerUsuario {

    private UsuarioDAO usuarioDAO;

    public ControllerUsuario() {
        this.usuarioDAO = new UsuarioDAO();

        try {
            usuarioDAO.garantirAdmin();
        } catch (IOException erro) {
            throw new RuntimeException(
                    "Não foi possível inicializar o usuário ADMIN.",
                    erro);
        }
    }

    public UsuarioDTO autenticar(String login, String senha)
            throws IOException, DadoInvalidoException {

        if (login == null || senha == null) {
            return null;
        }

        Usuario usuario = usuarioDAO.buscar(login.trim());

        if (usuario == null) {
            return null;
        }

        if (usuario.getSenhaHash() == null ||
                !usuario.getSenhaHash().equals(senha)) {
            return null;
        }

        if (usuario.getEmpresa() != null && !usuario.getEmpresa().isAtivo()) {
            throw new DadoInvalidoException(
                    "Empresa inativa. Procure o administrador.");
        }

        return new UsuarioDTO(
                usuario.getLogin(),
                null,
                usuario.getPerfil(),
                usuario.getEmpresa());
    }

    public void cadastrar(UsuarioDTO usuarioDTO, Empresa empresa)
            throws IOException, DadoInvalidoException {

        if (usuarioDTO == null) {
            throw new DadoInvalidoException(
                    "Os dados do usuário não foram informados.");
        }

        if (empresa == null) {
            throw new DadoInvalidoException(
                    "O usuário precisa estar vinculado a uma empresa.");
        }

        if (usuarioDTO.getPerfil() != Perfil.CLIENTE) {
            throw new DadoInvalidoException(
                    "Este cadastro permite apenas usuários CLIENTE.");
        }

        if (usuarioDTO.getLogin() == null ||
                usuarioDTO.getLogin().isBlank()) {
            throw new DadoInvalidoException("Login inválido.");
        }

        if (usuarioDTO.getSenha() == null ||
                usuarioDTO.getSenha().isBlank()) {
            throw new DadoInvalidoException("Senha inválida.");
        }

        // RN09: senha com no mínimo 3 caracteres
        if (usuarioDTO.getSenha().length() < 3) {
            throw new DadoInvalidoException(
                    "A senha deve ter pelo menos 3 caracteres.");
        }

        if (Validador.temSeparador(usuarioDTO.getLogin())) {
            throw new DadoInvalidoException(
                    "O login não pode conter ';', ',' ou '|'.");
        }

        if (Validador.temSeparador(usuarioDTO.getSenha())) {
            throw new DadoInvalidoException(
                    "A senha não pode conter ';', ',' ou '|'.");
        }

        if (usuarioDAO.buscar(usuarioDTO.getLogin()) != null) {
            throw new DadoInvalidoException(
                    "Já existe um usuário com esse login.");
        }

        for (Usuario existente : usuarioDAO.listar()) {
            if (existente.getPerfil() == Perfil.CLIENTE &&
                    existente.getEmpresa() != null &&
                    existente.getEmpresa().getId() == empresa.getId()) {

                throw new DadoInvalidoException(
                        "Esta empresa já possui um usuário CLIENTE.");
            }
        }

        Usuario usuario = new Usuario(
                usuarioDTO.getLogin(),
                usuarioDTO.getSenha(),
                Perfil.CLIENTE,
                empresa);

        usuarioDAO.salvar(usuario);
    }

    public Usuario buscarPorEmpresa(int idEmpresa) throws IOException {
        return usuarioDAO.buscarPorEmpresa(idEmpresa);
    }

    public void redefinirSenha(int idEmpresa, String novaSenha)
            throws IOException, DadoInvalidoException {

        if (novaSenha == null || novaSenha.isBlank()) {
            throw new DadoInvalidoException("Informe a nova senha.");
        }

        // RN09: senha com no mínimo 3 caracteres
        if (novaSenha.length() < 3) {
            throw new DadoInvalidoException(
                    "A senha deve ter pelo menos 3 caracteres.");
        }

        if (Validador.temSeparador(novaSenha)) {
            throw new DadoInvalidoException(
                    "A senha não pode conter ';', ',' ou '|'.");
        }

        boolean atualizado = usuarioDAO.atualizarSenha(idEmpresa, novaSenha);

        if (!atualizado) {
            throw new DadoInvalidoException(
                    "Não foi encontrado um usuário vinculado a esta empresa.");
        }
    }

    public void excluirPorEmpresa(int idEmpresa) throws IOException {
        usuarioDAO.excluirPorEmpresa(idEmpresa);
    }
}
