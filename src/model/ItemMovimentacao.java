package model;

import exception.DadoInvalidoException;

public class ItemMovimentacao {

    private Produto produto;
    private double quantidade;
    private double precoUnitario;

    public ItemMovimentacao(Produto produto, double quantidade, double precoUnitario) throws DadoInvalidoException {
        setProduto(produto);
        setQuantidade(quantidade);
        setPrecoUnitario(precoUnitario);
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) throws DadoInvalidoException {
        if (produto == null) {
            throw new DadoInvalidoException("O item precisa ter um produto.");
        }
        this.produto = produto;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) throws DadoInvalidoException {
        if (quantidade <= 0) {
            throw new DadoInvalidoException("A quantidade deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) throws DadoInvalidoException {
        if (precoUnitario <= 0) {
            throw new DadoInvalidoException("Preço unitário tem que ser maior que zero.");
        }
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return quantidade * precoUnitario;
    }

    @Override
    public String toString() {
        return "\nProduto: " + produto.getNome()
                + "\nQuantidade: " + quantidade
                + "\nPreco unitario: " + precoUnitario
                + "\nSubtotal: " + getSubtotal();
    }
}
