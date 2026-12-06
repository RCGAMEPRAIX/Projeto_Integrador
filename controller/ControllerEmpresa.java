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

        validarSeparadores(empresaDTO);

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

    // RN06
    private void validarSeparadores(EmpresaDTO dto) throws DadoInvalidoException {
        String aviso = " não pode conter ';', ',' ou '|'.";
        if (Validador.temSeparador(dto.getCnpj())) {
            throw new DadoInvalidoException("O CNPJ" + aviso);
        }
        if (Validador.temSeparador(dto.getRazaoSocial())) {
            throw new DadoInvalidoException("A Razão Social" + aviso);
        }
        if (Validador.temSeparador(dto.getTelefone())) {
            throw new DadoInvalidoException("O telefone" + aviso);
        }
        if (Validador.temSeparador(dto.getEmail())) {
            throw new DadoInvalidoException("O e-mail" + aviso);
        }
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
        validarSeparadores(empresaDTO);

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

    // RF03: "excluir" apenas inativa. Nada é apagado; o CNPJ continua reservado
    // (RN03), o histórico é mantido e o login do cliente fica bloqueado (RN09).
    public void excluir(String cnpj) throws IOException, DadoInvalidoException {

        Empresa empresa = empresaDAO.buscar(cnpj);

        if (empresa == null) {
            throw new DadoInvalidoException("Empresa não encontrada.");
        }

        if (!empresa.isAtivo()) {
            throw new DadoInvalidoException("A empresa já está inativa.");
        }

        empresa.setAtivo(false);
        empresaDAO.atualizar(cnpj, empresa);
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
