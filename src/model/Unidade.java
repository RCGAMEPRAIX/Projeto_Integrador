package model;

import exception.DadoInvalidoException;

public class Unidade extends Produto {

    private int qtdUnidade;

    public Unidade(String codigo, String nome, String descricao, String categoria, Empresa empresa,
            double precoCusto, double preco, double precoAtacado, double qtdMinAtacado,
            double estoqueMinimo) throws DadoInvalidoException {
        super(codigo, nome, descricao, categoria, empresa, precoCusto, preco,
                precoAtacado, qtdMinAtacado, estoqueMinimo);
    }

    @Override
    public double getQuantidade() {
        return qtdUnidade;
    }

    @Override
    public void setQuantidade(double quantidade) throws DadoInvalidoException {
        if (quantidade < 0) {
            throw new DadoInvalidoException("Quantidade não pode ser negativa.");
        }
        if (quantidade != Math.floor(quantidade)) {
            throw new DadoInvalidoException("Produto vendido por unidade só aceita número inteiro.");
        }
        this.qtdUnidade = (int) quantidade;
    }

    @Override
    public String getUnidadeMedida() {
        return "UN";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nQuantidade: " + getQuantidade() + " " + getUnidadeMedida();
    }
}