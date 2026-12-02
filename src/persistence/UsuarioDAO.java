package persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Empresa;
import model.Perfil;
import model.Usuario;

public class UsuarioDAO implements Repositorio<Usuario> {

    private String caminhoArquivo = "src/data/ListagemUsuario.txt";

    private String paraLinha(Usuario usuario) {

        String idEmpresa = "";

        if (usuario.getEmpresa() != null) {
            idEmpresa = String.valueOf(usuario.getEmpresa().getId());
        }

        return usuario.getLogin() + ";" +
                usuario.getSenhaHash() + ";" +
                usuario.getPerfil() + ";" +
                idEmpresa;

    }

    private Usuario deLinha(String linha, Map<String, Empresa> empresas) {

        String[] dados = linha.split(";", -1);

        String login = dados[0];
        String senhaHash = dados[1];
        Perfil perfil = Perfil.valueOf(dados[2]);
        String idEmpresa = dados[3];

        // ADMIN não possui empresa vinculada.
        if (idEmpresa.isBlank()) {
            return new Usuario(login, senhaHash, perfil);
        }

        // Recupera a empresa correspondente ao ID.
        Empresa empresa = empresas.get(idEmpresa);

        if (empresa == null) {
            throw new IllegalStateException(
                    "Empresa vinculada ao usuário não encontrada.");
        }

        return new Usuario(login, senhaHash, perfil, empresa);
    }

    @Override
    public List<Usuario> listar() throws IOException {

        List<Usuario> usuarios = new ArrayList<>();

        // Recupera todas as empresas cadastradas.
        EmpresaDAO empresaDAO = new EmpresaDAO();
        List<Empresa> listaEmpresas = empresaDAO.listar();

        // Cria um mapa para localizar empresas pelo ID.
        Map<String, Empresa> empresas = new HashMap<>();

        for (Empresa empresa : listaEmpresas) {
            empresas.put(String.valueOf(empresa.getId()), empresa);
        }

        // Lê os usuários armazenados no arquivo.
        try (BufferedReader leitor = new BufferedReader(
                new FileReader(caminhoArquivo))) {

            String linha;

            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }

                Usuario usuario = deLinha(linha, empresas);
                usuarios.add(usuario);

            }
        }

        return usuarios;
    }

    @Override
    public void salvar(Usuario objeto) throws IOException {
        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, true))) {

            escritor.write(paraLinha(objeto));
            escritor.newLine();
        }
    }

    @Override
    public Usuario buscar(String chave) throws IOException {
        List<Usuario> usuarios = listar();

        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equals(chave)) {
                return usuario;
            }
        }

        return null;
    }

    public void garantirAdmin() throws IOException {

        java.io.File arquivo = new java.io.File(caminhoArquivo);

        // Garante que a pasta e o arquivo existam.
        java.io.File pasta = arquivo.getParentFile();

        if (pasta != null && !pasta.exists()) {
            pasta.mkdirs();
        }

        if (!arquivo.exists()) {
            arquivo.createNewFile();
        }

        // Verifica se o ADMIN já está cadastrado.
        Usuario admin = buscar("admin");

        if (admin == null) {
            Usuario novoAdmin = new Usuario(
                    "admin",
                    "admin123",
                    Perfil.ADMIN);

            salvar(novoAdmin);

        } else if (admin.getPerfil() != Perfil.ADMIN) {
            throw new IOException(
                    "O login reservado admin está sendo usado por outro perfil.");
        }
    }

    public Usuario buscarPorEmpresa(int idEmpresa) throws IOException {
        List<Usuario> usuarios = listar();

        for (Usuario usuario : usuarios) {
            if (usuario.getPerfil() == Perfil.CLIENTE &&
                    usuario.getEmpresa() != null &&
                    usuario.getEmpresa().getId() == idEmpresa) {

                return usuario;
            }
        }

        return null;
    }

    public boolean atualizarSenha(int idEmpresa, String novaSenha)
            throws IOException {

        List<Usuario> usuarios = listar();
        boolean encontrou = false;

        for (Usuario usuario : usuarios) {
            if (usuario.getPerfil() == Perfil.CLIENTE &&
                    usuario.getEmpresa() != null &&
                    usuario.getEmpresa().getId() == idEmpresa) {

                usuario.setSenhaHash(novaSenha);
                encontrou = true;
                break;
            }
        }

        if (!encontrou) {
            return false;
        }

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, false))) {

            for (Usuario usuario : usuarios) {
                escritor.write(paraLinha(usuario));
                escritor.newLine();
            }
        }

        return true;
    }

    @Override
    public void excluir(String chave) throws IOException {
        List<Usuario> usuarios = listar();

        boolean encontrou = usuarios.removeIf(
                usuario -> usuario.getLogin().equals(chave));

        if (!encontrou) {
            System.out.println("Usuário não encontrado.");
            return;
        }

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, false))) {

            for (Usuario usuario : usuarios) {
                escritor.write(paraLinha(usuario));
                escritor.newLine();
            }
        }
    }

    public void excluirPorEmpresa(int idEmpresa) throws IOException {
        List<Usuario> usuarios = listar();

        usuarios.removeIf(usuario -> usuario.getPerfil() == Perfil.CLIENTE &&
                usuario.getEmpresa() != null &&
                usuario.getEmpresa().getId() == idEmpresa);

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, false))) {

            for (Usuario usuario : usuarios) {
                escritor.write(paraLinha(usuario));
                escritor.newLine();
            }
        }
    }

}
