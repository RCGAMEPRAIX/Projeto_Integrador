package persistence;

import exception.DadoInvalidoException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Compra;
import model.Empresa;
import model.ItemMovimentacao;
import model.Produto;

public class CompraDAO implements Repositorio<Compra> {

    private String caminhoArquivo = "src/data/compras.csv";

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

        @Override
    public void salvar(Compra objeto) throws IOException {
        List<Compra> compras = listar();

        if (objeto.getId() == 0) {
            int maiorId = 0;
            for (Compra c : compras) {
                if (c.getId() > maiorId) {
                    maiorId = c.getId();
                }
            }
            objeto.setId(maiorId + 1);
        }

        boolean substituiu = false;
        for (int i = 0; i < compras.size(); i++) {
            if (compras.get(i).getId() == objeto.getId()) {
                compras.set(i, objeto);
                substituiu = true;
                break;
            }
        }
        if (!substituiu) {
            compras.add(objeto);
        }

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            for (Compra c : compras) {
                escritor.println(paraLinha(c));
            }
        }
    }

    @Override
    public List<Compra> listar() throws IOException {
        List<Compra> compras = new ArrayList<>();
        File arquivo = new File(caminhoArquivo);

        if (!arquivo.exists()) {
            if (arquivo.getParentFile() != null) {
                arquivo.getParentFile().mkdirs();
            }
            arquivo.createNewFile();
            return compras;
        }

        EmpresaDAO empresaDAO = new EmpresaDAO();
        Map<String, Empresa> empresas = new HashMap<>();
        for (Empresa e : empresaDAO.listar()) {
            empresas.put(e.getCnpj(), e);
        }

        ProdutoDAO produtoDAO = new ProdutoDAO();
        Map<String, Produto> produtos = new HashMap<>();
        for (Produto p : produtoDAO.listar()) {
            produtos.put(p.getCodigo(), p);
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                compras.add(deLinha(linha, empresas, produtos));
            }
        }
        return compras;
    }

        @Override
    public Compra buscar(String chave) throws IOException {
        for (Compra c : listar()) {
            if (String.valueOf(c.getId()).equals(chave.trim())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public void excluir(String chave) throws IOException {
        List<Compra> compras = listar();
        compras.removeIf(c -> String.valueOf(c.getId()).equals(chave.trim()));

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            for (Compra c : compras) {
                escritor.println(paraLinha(c));
            }
        }
    }

    private String paraLinha(Compra objeto) {
        String textoItens = "";
        for (ItemMovimentacao item : objeto.getItens()) {
            if (!textoItens.isEmpty()) {
                textoItens += "|";
            }
            textoItens += item.getProduto().getCodigo() + ","
                    + item.getQuantidade() + ","
                    + item.getPrecoUnitario();
        }
        return objeto.getId() + ";"
                + objeto.getData() + ";"
                + objeto.getEmpresa().getCnpj() + ";"
                + textoItens;
    }

    private Compra deLinha(String linha, Map<String, Empresa> empresas, Map<String, Produto> produtos) throws IOException {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            throw new IOException("Linha com número de campos errado em " + caminhoArquivo + ": " + linha);
        }
        Empresa empresa = empresas.get(campos[2]);
        if (empresa == null) {
            throw new IOException("Empresa não encontrada em " + caminhoArquivo + ": " + linha);
        }
        try {
            Compra compra = new Compra();
            compra.setId(Integer.parseInt(campos[0]));
            compra.setData(LocalDate.parse(campos[1]));
            compra.setEmpresa(empresa);

            String[] itens = campos[3].split("\\|");
            for (String textoItem : itens) {
                String[] partes = textoItem.split(",");
                if (partes.length != 3) {
                    throw new IOException("Linha com número de itens errado em " + caminhoArquivo + ": " + linha);
                }
                Produto produto = produtos.get(partes[0]);
                if (produto == null) {
                    throw new IOException("Produto não encontrado em " + caminhoArquivo + ": " + linha);
                }
                ItemMovimentacao item = new ItemMovimentacao();
                item.setProduto(produto);
                item.setQuantidade(Double.parseDouble(partes[1]));
                item.setPrecoUnitario(Double.parseDouble(partes[2]));
                compra.adicionarItem(item);
            }

            return compra;
        } catch (NumberFormatException | DateTimeParseException | DadoInvalidoException e) {
            throw new IOException("Linha inválida em " + caminhoArquivo + ": " + linha + " (" + e.getMessage() + ")");
        }
    }
}
