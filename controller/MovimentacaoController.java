package controller;

import dto.ItemMovimentacaoDTO;
import dto.MovimentacaoDTO;
import exception.DadoInvalidoException;
import exception.EstoqueInsuficienteException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Compra;
import model.Empresa;
import model.ItemMovimentacao;
import model.Movimentacao;
import model.Produto;
import model.Venda;
import persistence.CompraDAO;
import persistence.EmpresaDAO;
import persistence.ProdutoDAO;
import persistence.VendaDAO;
import util.Sessao;

public class MovimentacaoController {

    private CompraDAO compraDAO = new CompraDAO();
    private VendaDAO vendaDAO = new VendaDAO();
    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private EmpresaDAO empresaDAO = new EmpresaDAO();

    public CompraDAO getCompraDAO() {
        return compraDAO;
    }

    public void setCompraDAO(CompraDAO compraDAO) {
        this.compraDAO = compraDAO;
    }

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

    public void registrarVenda(MovimentacaoDTO dto) throws EstoqueInsuficienteException, DadoInvalidoException, IOException {
        Venda venda = paraVenda(dto);

        List<Double> saldosAntigos = new ArrayList<>();
        for (ItemMovimentacao item : venda.getItens()) {
            saldosAntigos.add(item.getProduto().getQuantidade());
        }

        venda.aplicarNoEstoque();

        try {
            for (ItemMovimentacao item : venda.getItens()) {
                produtoDAO.salvar(item.getProduto());
            }
            vendaDAO.salvar(venda);
        } catch (IOException e) {
            for (int i = 0; i < venda.getItens().size(); i++) {
                Produto produto = venda.getItens().get(i).getProduto();
                produto.setQuantidade(saldosAntigos.get(i));
                produtoDAO.salvar(produto);
            }
            throw e;
        }
    }

    public List<MovimentacaoDTO> listarVendas(LocalDate inicio, LocalDate fim, String codigoProduto) throws DadoInvalidoException, IOException {
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new DadoInvalidoException("Período inválido: a data final não pode ser anterior à data inicial.");
        }

        String cnpjLogado = Sessao.getCnpjEmpresa();
        List<MovimentacaoDTO> lista = new ArrayList<>();
        for (Venda venda : vendaDAO.listar()) {
            if (cnpjLogado != null && !venda.getEmpresa().getCnpj().equals(cnpjLogado)) {
                continue;
            }
            if (inicio != null && venda.getData().isBefore(inicio)) {
                continue;
            }
            if (fim != null && venda.getData().isAfter(fim)) {
                continue;
            }
            if (codigoProduto != null) {
                boolean temProduto = false;
                for (ItemMovimentacao item : venda.getItens()) {
                    if (item.getProduto().getCodigo().equalsIgnoreCase(codigoProduto)) {
                        temProduto = true;
                    }
                }
                if (!temProduto) {
                    continue;
                }
            }
            lista.add(paraDTO(venda));
        }

        lista.sort((a, b) -> {
            int comparacao = b.getData().compareTo(a.getData());
            if (comparacao != 0) {
                return comparacao;
            }
            return b.getId() - a.getId();
        });
        return lista;
    }

    public boolean temMovimentacao(Produto produto) throws IOException {
        for (Compra compra : compraDAO.listar()) {
            for (ItemMovimentacao item : compra.getItens()) {
                if (item.getProduto().getCodigo().equalsIgnoreCase(produto.getCodigo())) {
                    return true;
                }
            }
        }
        for (Venda venda : vendaDAO.listar()) {
            for (ItemMovimentacao item : venda.getItens()) {
                if (item.getProduto().getCodigo().equalsIgnoreCase(produto.getCodigo())) {
                    return true;
                }
            }
        }
        return false;
    }

    private MovimentacaoDTO paraDTO(Movimentacao movimentacao) {
        MovimentacaoDTO dto = new MovimentacaoDTO();
        dto.setId(movimentacao.getId());
        dto.setData(movimentacao.getData());
        dto.setCnpjEmpresa(movimentacao.getEmpresa().getCnpj());

        List<ItemMovimentacaoDTO> itens = new ArrayList<>();
        for (ItemMovimentacao item : movimentacao.getItens()) {
            ItemMovimentacaoDTO itemDTO = new ItemMovimentacaoDTO();
            itemDTO.setCodigoProduto(item.getProduto().getCodigo());
            itemDTO.setNomeProduto(item.getProduto().getNome());
            itemDTO.setUnidadeMedida(item.getProduto().getUnidadeMedida());
            itemDTO.setQuantidade(item.getQuantidade());
            itemDTO.setPrecoUnitario(item.getPrecoUnitario());
            itemDTO.setSubtotal(item.getSubtotal());
            itens.add(itemDTO);
        }
        dto.setItens(itens);
        dto.setTotal(movimentacao.calcularTotal());
        return dto;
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
            ItemMovimentacao item = new ItemMovimentacao();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(produto.precoPara(itemDTO.getQuantidade()));
            venda.adicionarItem(item);
        }
        return venda;
    }
}
