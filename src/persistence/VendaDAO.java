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
import model.Empresa;
import model.ItemMovimentacao;
import model.Produto;
import model.Venda;

public class VendaDAO implements Repositorio<Venda> {

    private String caminhoArquivo = "src/data/vendas.csv";

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    @Override
    public void salvar(Venda objeto) throws IOException {
        List<Venda> vendas = listar();
        if (objeto.getId() == 0) {
            int maiorId = 0;
            for (Venda v : vendas) {
                if (v.getId() > maiorId) {
                    maiorId = v.getId();
                }
            }
            objeto.setId(maiorId + 1);
        }
        boolean substituiu = false;
        for (int i = 0; i < vendas.size(); i++) {
            if (vendas.get(i).getId() == objeto.getId()) {
                vendas.set(i, objeto);
                substituiu = true;
                break;
            }
        }
        if (!substituiu) {
            vendas.add(objeto);
        }

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            for (Venda v : vendas) {
                escritor.println(paraLinha(v));
            }
        }
    }

    @Override
    public List<Venda> listar() throws IOException {
        List<Venda> vendas = new ArrayList<>();
        File arquivo = new File(caminhoArquivo);

        if (!arquivo.exists()) {
            return vendas;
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
                vendas.add(deLinha(linha, empresas, produtos));
            }
        }
        return vendas;
    }

    @Override
    public Venda buscar(String chave) throws IOException {
        for (Venda v : listar()) {
            if (String.valueOf(v.getId()).equals(chave.trim())) {
                return v;
            }
        }
        return null;
    }

    @Override
    public void excluir(String chave) throws IOException {
        List<Venda> vendas = listar();
        vendas.removeIf(v -> String.valueOf(v.getId()).equals(chave.trim()));

        File arquivo = new File(caminhoArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter escritor = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            for (Venda v : vendas) {
                escritor.println(paraLinha(v));
            }
        }
    }

    private String paraLinha(Venda objeto) {
        String itens = "";
        for (ItemMovimentacao item : objeto.getItens()) {
            if (!itens.isEmpty()) {
                itens += "|";
            }
            itens += item.getProduto().getCodigo() + ","
                    + item.getQuantidade() + ","
                    + item.getPrecoUnitario();
        }
        return objeto.getId() + ";"
                + objeto.getData() + ";"
                + objeto.getEmpresa().getCnpj() + ";"
                + itens;
    }

    private Venda deLinha(String linha, Map<String, Empresa> empresas, Map<String, Produto> produtos) throws IOException {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            throw new IOException("Linha com número de campos errado em " + caminhoArquivo + ": " + linha);
        }

        try {
            Empresa empresa = empresas.get(campos[2]);
            if (empresa == null) {
                throw new IOException("Empresa da venda não encontrada em " + caminhoArquivo + ": " + campos[2]);
            }

            Venda venda = new Venda();
            venda.setId(Integer.parseInt(campos[0]));
            venda.setData(LocalDate.parse(campos[1]));
            venda.setEmpresa(empresa);

            for (String texto : campos[3].split("\\|")) {
                String[] item = texto.split(",");
                if (item.length != 3) {
                    throw new IOException("Item inválido em " + caminhoArquivo + ": " + texto);
                }
                Produto produto = produtos.get(item[0]);
                if (produto == null) {
                    throw new IOException("Produto da venda não encontrado em " + caminhoArquivo + ": " + item[0]);
                }
                ItemMovimentacao itemVenda = new ItemMovimentacao();
                itemVenda.setProduto(produto);
                itemVenda.setQuantidade(Double.parseDouble(item[1]));
                itemVenda.setPrecoUnitario(Double.parseDouble(item[2]));
                venda.adicionarItem(itemVenda);
            }
            return venda;

        } catch (NumberFormatException | DateTimeParseException | DadoInvalidoException e) {
            throw new IOException("Linha inválida em " + caminhoArquivo + ": " + linha + " (" + e.getMessage() + ")");
        }
    }
}
