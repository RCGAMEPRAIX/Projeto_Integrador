package controller;

import util.Validador;

import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

import model.Empresa;
import dto.EmpresaDTO;
import dto.UsuarioDTO;
import exception.DadoInvalidoException;
import persistence.EmpresaDAO;

public class ControllerEmpresa {
    private EmpresaDAO empresaDAO;
    private ControllerUsuario controllerUsuario;

    public ControllerEmpresa() {
        this.empresaDAO = new EmpresaDAO();
        this.controllerUsuario = new ControllerUsuario();
    }

    public void cadastrar(EmpresaDTO empresaDTO) throws IOException, DadoInvalidoException {

        if (empresaDTO == null) {
            throw new DadoInvalidoException(
                    "Os dados da empresa não foram informados.");
        }

        if (empresaDTO.getCnpj() != null &&
                empresaDTO.getCnpj().contains(";")) {
            throw new DadoInvalidoException(
                    "O CNPJ não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getRazaoSocial() != null &&
                empresaDTO.getRazaoSocial().contains(";")) {
            throw new DadoInvalidoException(
                    "A Razão Social não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getTelefone() != null &&
                empresaDTO.getTelefone().contains(";")) {
            throw new DadoInvalidoException(
                    "O telefone não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getEmail() != null &&
                empresaDTO.getEmail().contains(";")) {
            throw new DadoInvalidoException(
                    "O e-mail não pode conter ponto e vírgula.");
        }

        if (!Validador.validarCnpj(empresaDTO.getCnpj())) {
            throw new DadoInvalidoException("CNPJ inválido.");
        }

        if (!Validador.validarEmail(empresaDTO.getEmail())) {
            throw new DadoInvalidoException("E-mail inválido.");
        }

        if (!Validador.validarTelefone(empresaDTO.getTelefone())) {
            throw new DadoInvalidoException("Telefone inválido.");
        }

        if (empresaDTO.getRazaoSocial() == null ||
                empresaDTO.getRazaoSocial().isBlank()) {
            throw new DadoInvalidoException("Razão Social inválida");
        }

        if (empresaDAO.buscar(empresaDTO.getCnpj()) != null) {
            throw new DadoInvalidoException(
                    "Já existe uma empresa cadastrada com esse CNPJ.");
        }

        empresaDTO.setCnpj(empresaDTO.getCnpj().toUpperCase().replaceAll("[./\\-\\s]", ""));

        Empresa empresa = empresaDTO.toEntity();
        empresaDAO.salvar(empresa);
    }

    public EmpresaDTO buscar(String cnpj) throws IOException {
        Empresa empresa = empresaDAO.buscar(cnpj);
        if (empresa == null) {
            return null;
        }

        return new EmpresaDTO(empresa);
    }

    public void editar(String cnpj, EmpresaDTO empresaDTO)
            throws IOException, DadoInvalidoException {

        if (empresaDTO == null) {
            throw new DadoInvalidoException(
                    "Os dados da empresa não foram informados.");
        }
        if (empresaDTO.getCnpj() != null &&
                empresaDTO.getCnpj().contains(";")) {
            throw new DadoInvalidoException(
                    "O CNPJ não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getRazaoSocial() != null &&
                empresaDTO.getRazaoSocial().contains(";")) {
            throw new DadoInvalidoException(
                    "A Razão Social não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getTelefone() != null &&
                empresaDTO.getTelefone().contains(";")) {
            throw new DadoInvalidoException(
                    "O telefone não pode conter ponto e vírgula.");
        }

        if (empresaDTO.getEmail() != null &&
                empresaDTO.getEmail().contains(";")) {
            throw new DadoInvalidoException(
                    "O e-mail não pode conter ponto e vírgula.");
        }

        if (!Validador.validarCnpj(cnpj)) {
            throw new DadoInvalidoException("CNPJ inválido.");
        }

        if (!cnpj.equals(empresaDTO.getCnpj())) {
            throw new DadoInvalidoException(
                    "Não é permitido alterar o CNPJ da empresa.");
        }

        if (!Validador.validarEmail(empresaDTO.getEmail())) {
            throw new DadoInvalidoException("E-mail inválido.");
        }

        if (!Validador.validarTelefone(empresaDTO.getTelefone())) {
            throw new DadoInvalidoException("Telefone inválido.");
        }

        if (empresaDTO.getRazaoSocial() == null ||
                empresaDTO.getRazaoSocial().isBlank()) {
            throw new DadoInvalidoException("Razão Social inválida.");
        }

        Empresa empresa = empresaDTO.toEntity();

        boolean atualizado = empresaDAO.atualizar(cnpj, empresa);

        if (!atualizado) {
            throw new DadoInvalidoException(
                    "Empresa não encontrada.");
        }
    }

    public List<EmpresaDTO> listar() throws IOException {

        List<Empresa> empresas = empresaDAO.listar();

        List<EmpresaDTO> empresasDTO = new ArrayList<>();

        for (Empresa empresa : empresas) {
            empresasDTO.add(new EmpresaDTO(empresa));
        }

        return empresasDTO;
    }

    public void excluir(String cnpj) throws IOException {

        Empresa empresa = empresaDAO.buscar(cnpj);

        if (empresa == null) {
            return;
        }

        controllerUsuario.excluirPorEmpresa(empresa.getId());

        empresaDAO.excluir(cnpj);
    }

    public void cadastrarComUsuario(
            EmpresaDTO empresaDTO,
            UsuarioDTO usuarioDTO)
            throws IOException, DadoInvalidoException {

        // Primeiro cadastra a empresa.
        cadastrar(empresaDTO);

        try {
            // Recupera a empresa com o ID gerado pelo DAO.
            Empresa empresa = empresaDAO.buscar(empresaDTO.getCnpj());

            if (empresa == null) {
                throw new IOException(
                        "Não foi possível recuperar a empresa cadastrada.");
            }

            // Cadastra o primeiro CLIENTE vinculado à empresa.
            controllerUsuario.cadastrar(usuarioDTO, empresa);

        } catch (IOException | DadoInvalidoException erro) {

            // Se o cadastro do usuário falhar, desfaz o cadastro da empresa.
            try {
                empresaDAO.excluir(empresaDTO.getCnpj());
            } catch (IOException erroExclusao) {
                erro.addSuppressed(erroExclusao);
            }

            throw erro;
        }
    }

}
