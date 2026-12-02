package controller;

import dto.ItemMovimentacaoDTO;
import dto.MovimentacaoDTO;
import exception.DadoInvalidoException;
import exception.EstoqueInsuficienteException;
import java.io.IOException;
import model.Empresa;
import model.ItemMovimentacao;
import model.Produto;
import model.Venda;
import persistence.EmpresaDAO;
import persistence.ProdutoDAO;
import persistence.VendaDAO;

public class MovimentacaoController {

    private VendaDAO vendaDAO = new VendaDAO();
    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private EmpresaDAO empresaDAO = new EmpresaDAO();

    public VendaDAO getVendaDAO() {
        return vendaDAO;
    }

    public void setVendaDAO(VendaDAO vendaDAO) {
        this.vendaDAO = vendaDAO;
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

    public void registrarVenda(MovimentacaoDTO dto) throws EstoqueInsuficienteException, DadoInvalidoException, IOException {
        Venda venda = paraVenda(dto);

        int maiorId = 0;
        for (Venda v : vendaDAO.listar()) {
            if (v.getId() > maiorId) {
                maiorId = v.getId();
            }
        }
        venda.setId(maiorId + 1);

        venda.aplicarNoEstoque();

        vendaDAO.salvar(venda);
        for (ItemMovimentacao item : venda.getItens()) {
            produtoDAO.salvar(item.getProduto());
        }
    }

    public boolean temMovimentacao(Produto produto) throws IOException {
        for (Venda venda : vendaDAO.listar()) {
            for (ItemMovimentacao item : venda.getItens()) {
                if (item.getProduto().getCodigo().equalsIgnoreCase(produto.getCodigo())) {
                    return true;
                }
            }
        }
        return false;
    }

    private Venda paraVenda(MovimentacaoDTO dto) throws DadoInvalidoException, IOException {
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new DadoInvalidoException("A venda precisa ter pelo menos um item.");
        }
        if (dto.getData() == null) {
            throw new DadoInvalidoException("Data da venda não informada.");
        }
        if (dto.getCnpjEmpresa() == null) {
            throw new DadoInvalidoException("Empresa não informada.");
        }
        Empresa empresa = empresaDAO.buscar(dto.getCnpjEmpresa());
        if (empresa == null) {
            throw new DadoInvalidoException("Empresa não encontrada.");
        }

        Venda venda = new Venda();
        venda.setData(dto.getData());
        venda.setEmpresa(empresa);

        for (ItemMovimentacaoDTO itemDTO : dto.getItens()) {
            Produto produto = produtoDAO.buscar(itemDTO.getCodigoProduto());
            if (produto == null) {
                throw new DadoInvalidoException("Produto não encontrado: " + itemDTO.getCodigoProduto());
            }
            double preco = produto.precoPara(itemDTO.getQuantidade());
            venda.adicionarItem(new ItemMovimentacao(produto, itemDTO.getQuantidade(), preco));
        }
        return venda;
    }
}
