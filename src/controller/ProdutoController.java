package controller;

import dto.ProdutoDTO;
import exception.DadoInvalidoException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Empresa;
import model.Litros;
import model.Metros;
import model.Produto;
import model.Quilogramas;
import model.Unidade;
import persistence.EmpresaDAO;
import persistence.ProdutoDAO;
import util.Sessao;

public class ProdutoController {

    private ProdutoDAO produtoDAO = new ProdutoDAO();
    private EmpresaDAO empresaDAO = new EmpresaDAO();
    private MovimentacaoController movController = new MovimentacaoController();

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

    public MovimentacaoController getMovController() {
        return movController;
    }

    public void setMovController(MovimentacaoController movController) {
        this.movController = movController;
    }

    public void cadastrar(ProdutoDTO dto) throws DadoInvalidoException, IOException {
        Produto produto = paraModel(dto);
        if (produtoDAO.buscar(produto.getCodigo()) != null) {
            throw new DadoInvalidoException("Código já existente.");
        }
        produtoDAO.salvar(produto);
    }

    public void editar(ProdutoDTO dto) throws DadoInvalidoException, IOException {
        Produto antigo = produtoDAO.buscar(dto.getCodigo());
        String cnpjLogado = Sessao.getCnpjEmpresa();
        if (antigo == null || (cnpjLogado != null && !antigo.getEmpresa().getCnpj().equals(cnpjLogado))) {
            throw new DadoInvalidoException("Produto não encontrado.");
        }
        if (!antigo.getUnidadeMedida().equals(dto.getUnidadeMedida())) {
            throw new DadoInvalidoException("A unidade de medida não pode ser alterada.");
        }
        Produto novo = paraModel(dto);
        novo.setQuantidade(antigo.getQuantidade());
        novo.setAtivo(antigo.isAtivo());
        produtoDAO.salvar(novo);
    }

    public void excluir(String codigo) throws DadoInvalidoException, IOException {
        Produto produto = produtoDAO.buscar(codigo);
        String cnpjLogado = Sessao.getCnpjEmpresa();
        if (produto == null || (cnpjLogado != null && !produto.getEmpresa().getCnpj().equals(cnpjLogado))) {
            throw new DadoInvalidoException("Produto não encontrado.");
        }
        if (movController.temMovimentacao(produto)) {
            produto.setAtivo(false);
            produtoDAO.salvar(produto);
        } else {
            produtoDAO.excluir(codigo);
        }
    }

    public ProdutoDTO buscar(String codigo) throws IOException {
        Produto produto = produtoDAO.buscar(codigo);
        String cnpjLogado = Sessao.getCnpjEmpresa();
        if (produto == null || (cnpjLogado != null && !produto.getEmpresa().getCnpj().equals(cnpjLogado))) {
            return null;
        }
        return paraDTO(produto);
    }

    public List<ProdutoDTO> listar() throws IOException {
        String cnpjLogado = Sessao.getCnpjEmpresa();
        List<ProdutoDTO> lista = new ArrayList<>();
        for (Produto p : produtoDAO.listar()) {
            if (cnpjLogado == null || p.getEmpresa().getCnpj().equals(cnpjLogado)) {
                lista.add(paraDTO(p));
            }
        }
        lista.sort((a, b) -> a.getCodigo().compareToIgnoreCase(b.getCodigo()));
        return lista;
    }

    public double consultarEstoque(String codigo) throws DadoInvalidoException, IOException {
        Produto produto = produtoDAO.buscar(codigo);
        if (produto == null) {
            throw new DadoInvalidoException("Produto não encontrado.");
        }
        return produto.getQuantidade();
    }

    public double calcularPreco(String codigo, double quantidade) throws DadoInvalidoException, IOException {
        Produto produto = produtoDAO.buscar(codigo);
        if (produto == null) {
            throw new DadoInvalidoException("Produto não encontrado.");
        }
        return produto.precoPara(quantidade);
    }

    public List<ProdutoDTO> listarAbaixoDoMinimo() throws IOException {
        List<ProdutoDTO> lista = new ArrayList<>();
        for (ProdutoDTO dto : listar()) {
            if (dto.isAtivo() && dto.getQuantidade() <= dto.getEstoqueMinimo()) {
                lista.add(dto);
            }
        }
        return lista;
    }

    private ProdutoDTO paraDTO(Produto produto) {
        ProdutoDTO dto = new ProdutoDTO();
        dto.setCodigo(produto.getCodigo());
        dto.setNome(produto.getNome());
        dto.setDescricao(produto.getDescricao());
        dto.setCategoria(produto.getCategoria());
        dto.setCnpjEmpresa(produto.getEmpresa().getCnpj());
        dto.setUnidadeMedida(produto.getUnidadeMedida());
        dto.setPrecoCusto(produto.getPrecoCusto());
        dto.setPreco(produto.getPreco());
        dto.setPrecoAtacado(produto.getPrecoAtacado());
        dto.setQtdMinAtacado(produto.getQtdMinAtacado());
        dto.setEstoqueMinimo(produto.getEstoqueMinimo());
        dto.setQuantidade(produto.getQuantidade());
        dto.setAtivo(produto.isAtivo());
        dto.setSituacaoEstoque(produto.getSituacaoEstoque());
        return dto;
    }

    private Produto paraModel(ProdutoDTO dto) throws DadoInvalidoException, IOException {
        if (dto.getCnpjEmpresa() == null) {
            throw new DadoInvalidoException("Empresa não informada.");
        }
        Empresa empresa = empresaDAO.buscar(dto.getCnpjEmpresa());
        if (empresa == null) {
            throw new DadoInvalidoException("Empresa não encontrada.");
        }
        if (dto.getUnidadeMedida() == null) {
            throw new DadoInvalidoException("Escolha a unidade de medida.");
        }

        switch (dto.getUnidadeMedida()) {
            case "UN":
                return new Unidade(dto.getCodigo(), dto.getNome(), dto.getDescricao(), dto.getCategoria(),
                        empresa, dto.getPrecoCusto(), dto.getPreco(), dto.getPrecoAtacado(),
                        dto.getQtdMinAtacado(), dto.getEstoqueMinimo());
            case "KG":
                return new Quilogramas(dto.getCodigo(), dto.getNome(), dto.getDescricao(), dto.getCategoria(),
                        empresa, dto.getPrecoCusto(), dto.getPreco(), dto.getPrecoAtacado(),
                        dto.getQtdMinAtacado(), dto.getEstoqueMinimo());
            case "L":
                return new Litros(dto.getCodigo(), dto.getNome(), dto.getDescricao(), dto.getCategoria(),
                        empresa, dto.getPrecoCusto(), dto.getPreco(), dto.getPrecoAtacado(),
                        dto.getQtdMinAtacado(), dto.getEstoqueMinimo());
            case "M":
                return new Metros(dto.getCodigo(), dto.getNome(), dto.getDescricao(), dto.getCategoria(),
                        empresa, dto.getPrecoCusto(), dto.getPreco(), dto.getPrecoAtacado(),
                        dto.getQtdMinAtacado(), dto.getEstoqueMinimo());
            default:
                throw new DadoInvalidoException("Unidade de medida inválida.");
        }
    }
}
