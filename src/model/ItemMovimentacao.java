package model;

import exception.DadoInvalidoException;

public class ItemMovimentacao {

    private Produto produto;
    private double quantidade;
    private double precoUnitario;

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) throws DadoInvalidoException {
        if (produto == null) {
            throw new DadoInvalidoException("Produto não informado.");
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
            throw new DadoInvalidoException("O preço unitário deve ser maior que zero.");
        }
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return getQuantidade() * getPrecoUnitario();
    }

    @Override
    public String toString() {
        return "\n===MOVIMENTAÇÃO ITEM==="
                + "\nProduto: " + produto.getNome()
                + "\nQuantidade: " + quantidade
                + "\nPreco unitário: " + precoUnitario;
    }
}
