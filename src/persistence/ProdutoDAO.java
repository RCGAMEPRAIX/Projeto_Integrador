package persistence;

import exception.DadoInvalidoException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Empresa;
import model.Litros;
import model.Metros;
import model.Produto;
import model.Quilogramas;
import model.Unidade;

public class ProdutoDAO implements Repositorio<Produto> {

    private String caminhoArquivo = ".\\src\\data\\produtos.csv";

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    @Override
    public void salvar(Produto objeto) throws IOException {
        List<Produto> produtos = listar();

        boolean substituiu = false;
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getCodigo().equalsIgnoreCase(objeto.getCodigo())) {
                produtos.set(i, objeto);
                substituiu = true;
                break;
            }
        }
        if (!substituiu) {
            produtos.add(objeto);
        }

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo))) {
            for (Produto p : produtos) {
                escritor.println(paraLinha(p));
            }
        }
    }

    @Override
    public List<Produto> listar() throws IOException {
        List<Produto> produtos = new ArrayList<>();
        File arquivo = new File(caminhoArquivo);

        if (!arquivo.exists()) {
            if (arquivo.getParentFile() != null) {
                arquivo.getParentFile().mkdirs();
            }
            arquivo.createNewFile();
            return produtos;
        }

        EmpresaDAO empresaDAO = new EmpresaDAO();
        empresaDAO.setCaminhoArquivo(new File(arquivo.getParentFile(), "empresas.csv").getPath());
        Map<String, Empresa> empresas = new HashMap<>();
        for (Empresa e : empresaDAO.listar()) {
            empresas.put(e.getCnpj(), e);
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                produtos.add(deLinha(linha, empresas));
            }
        }
        return produtos;
    }

    @Override
    public Produto buscar(String chave) throws IOException {
        for (Produto p : listar()) {
            if (p.getCodigo().equalsIgnoreCase(chave.trim())) {
                return p;
            }
        }
        return null;
    }

    @Override
    public void excluir(String chave) throws IOException {
        List<Produto> produtos = listar();
        produtos.removeIf(p -> p.getCodigo().equalsIgnoreCase(chave.trim()));

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo))) {
            for (Produto p : produtos) {
                escritor.println(paraLinha(p));
            }
        }
    }

    private String paraLinha(Produto objeto) {
        return objeto.getCodigo() + ";"
                + objeto.getNome() + ";"
                + objeto.getDescricao() + ";"
                + objeto.getCategoria() + ";"
                + objeto.getEmpresa().getCnpj() + ";"
                + objeto.getUnidadeMedida() + ";"
                + objeto.getPrecoCusto() + ";"
                + objeto.getPreco() + ";"
                + objeto.getPrecoAtacado() + ";"
                + objeto.getQtdMinAtacado() + ";"
                + objeto.getEstoqueMinimo() + ";"
                + objeto.getQuantidade() + ";"
                + objeto.isAtivo();
    }

    private Produto deLinha(String linha, Map<String, Empresa> empresas) throws IOException {
        String[] campos = linha.split(";", -1);
        if (campos.length != 13) {
            throw new IOException("Linha com número de campos errado em " + caminhoArquivo + ": " + linha);
        }

        try {
            String codigo = campos[0];
            String nome = campos[1];
            String descricao = campos[2];
            String categoria = campos[3];
            Empresa empresa = empresas.get(campos[4]);
            String unidade = campos[5];
            double precoCusto = Double.parseDouble(campos[6]);
            double preco = Double.parseDouble(campos[7]);
            double precoAtacado = Double.parseDouble(campos[8]);
            double qtdMinAtacado = Double.parseDouble(campos[9]);
            double estoqueMinimo = Double.parseDouble(campos[10]);
            double quantidade = Double.parseDouble(campos[11]);
            boolean ativo = Boolean.parseBoolean(campos[12]);

            Produto produto;
            switch (unidade) {
                case "UN":
                    produto = new Unidade(codigo, nome, descricao, categoria, empresa,
                            precoCusto, preco, precoAtacado, qtdMinAtacado, estoqueMinimo);
                    break;
                case "KG":
                    produto = new Quilogramas(codigo, nome, descricao, categoria, empresa,
                            precoCusto, preco, precoAtacado, qtdMinAtacado, estoqueMinimo);
                    break;
                case "L":
                    produto = new Litros(codigo, nome, descricao, categoria, empresa,
                            precoCusto, preco, precoAtacado, qtdMinAtacado, estoqueMinimo);
                    break;
                case "M":
                    produto = new Metros(codigo, nome, descricao, categoria, empresa,
                            precoCusto, preco, precoAtacado, qtdMinAtacado, estoqueMinimo);
                    break;
                default:
                    throw new IOException("Unidade de medida desconhecida em " + caminhoArquivo + ": " + unidade);
            }

            produto.setQuantidade(quantidade);
            produto.setAtivo(ativo);
            return produto;

        } catch (NumberFormatException | DadoInvalidoException e) {
            throw new IOException("Linha inválida em " + caminhoArquivo + ": " + linha + " (" + e.getMessage() + ")");
        }
    }
}
