package controller;

import persistence.CompraDAO;
import persistence.EmpresaDAO;
import persistence.ProdutoDAO;
import dto.ItemMovimentacaoDTO;
import dto.MovimentacaoDTO;
import exception.DadoInvalidoException;
import java.io.IOException;
import java.time.LocalDate;
import model.Compra;
import model.ItemMovimentacao;
import model.Produto;

public class MovimentacaoController {

    private CompraDAO compraDAO = new CompraDAO();
    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private EmpresaDAO empresaDAO = new EmpresaDAO();

    public CompraDAO getCompraDAO() {
        return compraDAO;
    }

    public void setCompraDAO(CompraDAO compraDAO) {
        this.compraDAO = compraDAO;
    }

    public ProdutoDAO getProdutoDAO() {
        return produtoDAO;
    }

    public void setProdutoDAO(ProdutoDAO produtoDAO) {
        this.produtoDAO = produtoDAO;
    }

    public EmpresaDAO getEmpresaDAO() {
        return empresaDAO;
    }

    public void setEmpresaDAO(EmpresaDAO empresaDAO) {
        this.empresaDAO = empresaDAO;
    }

        public void registrarCompra(MovimentacaoDTO dto) throws DadoInvalidoException, IOException {
        if (dto.getItens().isEmpty()) {
            throw new DadoInvalidoException("Informe o produto da entrada.");
        }
        Compra compra = paraCompra(dto);
        Produto produto = compra.getItens().get(0).getProduto();

        if (!produto.isAtivo()) {
            throw new DadoInvalidoException("Produto inativo não recebe entrada.");
        }
        if (!produto.getEmpresa().isAtivo()) {
            throw new DadoInvalidoException("Escolha uma empresa ativa.");
        }

        double saldoAntigo = produto.getQuantidade();
        compra.aplicarNoEstoque();
        produtoDAO.salvar(produto);
        try {
            compraDAO.salvar(compra);
        } catch (IOException e) {
            produto.setQuantidade(saldoAntigo);
            produtoDAO.salvar(produto);
            throw e;
        }
    }

    public boolean temMovimentacao(Produto produto) throws IOException {
        for (Compra compra : compraDAO.listar()) {
            for (ItemMovimentacao item : compra.getItens()) {
                if (item.getProduto().getCodigo().equalsIgnoreCase(produto.getCodigo())) {
                    return true;
                }
            }
        }
        return false;
    }

    private Compra paraCompra(MovimentacaoDTO dto) throws DadoInvalidoException, IOException {
        Compra compra = new Compra();
        Produto produto = null;
        for (ItemMovimentacaoDTO itemDTO : dto.getItens()) {
            produto = produtoDAO.buscar(itemDTO.getCodigoProduto());
            if (produto == null) {
                throw new DadoInvalidoException("Produto não encontrado.");
            }
            ItemMovimentacao item = new ItemMovimentacao();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(itemDTO.getPrecoUnitario());
            compra.adicionarItem(item);
        }
        compra.setData(LocalDate.now());
        compra.setEmpresa(produto.getEmpresa());
        return compra;
    }
}
