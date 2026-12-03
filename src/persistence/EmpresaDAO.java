package persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import model.Empresa;

public class EmpresaDAO implements Repositorio<Empresa> {

    private String caminhoArquivo = "src/data/ListagemEmpresa.txt";

    public String getCaminhoArquivo() {
        return caminhoArquivo;

    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;

    }

    @Override
    public List<Empresa> listar() throws IOException {

        List<Empresa> empresas = new ArrayList<>();

        File arquivo = new File(caminhoArquivo);

        if (!arquivo.exists()) {
            if (arquivo.getParentFile() != null) {
                arquivo.getParentFile().mkdirs();
            }
            arquivo.createNewFile();
            return empresas;
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;

            while ((linha = leitor.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                Empresa empresa = deLinha(linha);
                empresas.add(empresa);
            }
        }

        return empresas;
    }

    private Empresa deLinha(String linha) {

        String[] dados = linha.split(";");

        int id = Integer.parseInt(dados[0]);

        Empresa empresa = new Empresa(
                id,
                dados[1],
                dados[2],
                dados[3],
                dados[4],
                Boolean.parseBoolean(dados[5]));

        return empresa;
    }

    private int gerarProximoId() throws IOException {
        List<Empresa> empresas = listar();

        int maiorId = 0;

        for (Empresa empresa : empresas) {
            if (empresa.getId() > maiorId) {
                maiorId = empresa.getId();
            }
        }

        return maiorId + 1;
    }

    @Override
    public Empresa buscar(String chave) throws IOException {
        List<Empresa> empresas = listar();

        for (Empresa empresa : empresas) {
            if (empresa.getCnpj().toUpperCase().replaceAll("[./\\-\\s]", "").equals(chave.toUpperCase().replaceAll("[./\\-\\s]", ""))) {
                return empresa;
            }
        }

        return null;
    }

    private String paraLinha(Empresa objeto) {
        return objeto.getId() + ";" +
                objeto.getCnpj() + ";" +
                objeto.getRazaoSocial() + ";" +
                objeto.getTelefone() + ";" +
                objeto.getEmail() + ";" +
                objeto.isAtivo();

    }

    @Override
    public void salvar(Empresa objeto) throws IOException {

        int id = gerarProximoId();

        Empresa novaEmpresa = new Empresa(
                id,
                objeto.getCnpj(),
                objeto.getRazaoSocial(),
                objeto.getTelefone(),
                objeto.getEmail(),
                objeto.isAtivo());

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, true))) {

            escritor.write(paraLinha(novaEmpresa));
            escritor.newLine();
        }
    }

    public boolean atualizar(String cnpj, Empresa empresaAtualizada)
            throws IOException {

        List<Empresa> empresas = listar();

        for (int i = 0; i < empresas.size(); i++) {

            Empresa empresa = empresas.get(i);

            if (empresa.getCnpj().toUpperCase().replaceAll("[./\\-\\s]", "").equals(cnpj.toUpperCase().replaceAll("[./\\-\\s]", ""))) {

                Empresa empresaAlterada = new Empresa(
                        empresa.getId(),
                        empresaAtualizada.getCnpj(),
                        empresaAtualizada.getRazaoSocial(),
                        empresaAtualizada.getTelefone(),
                        empresaAtualizada.getEmail(),
                        empresaAtualizada.isAtivo());

                empresas.set(i, empresaAlterada);

                try (BufferedWriter escritor = new BufferedWriter(
                        new FileWriter(caminhoArquivo, false))) {

                    for (Empresa e : empresas) {
                        escritor.write(paraLinha(e));
                        escritor.newLine();
                    }
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public void excluir(String chave) throws IOException {

        List<Empresa> empresas = listar();

        boolean encontrou = empresas.removeIf(
                empresa -> empresa.getCnpj().toUpperCase().replaceAll("[./\\-\\s]", "").equals(chave.toUpperCase().replaceAll("[./\\-\\s]", "")));

        if (!encontrou) {
            System.out.println("Empresa não encontrada");
            return;
        }

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(caminhoArquivo, false))) {

            for (Empresa empresa : empresas) {
                escritor.write(paraLinha(empresa));
                escritor.newLine();
            }
        }
    }
}