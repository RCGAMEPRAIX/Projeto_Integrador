package model;

import exception.DadoInvalidoException;

public class Metros extends Produto {

    private double qtdMetros;

    public Metros(String codigo, String nome, String descricao, String categoria, Empresa empresa,
            double precoCusto, double preco, double precoAtacado, double qtdMinAtacado,
            double estoqueMinimo) throws DadoInvalidoException {
        super(codigo, nome, descricao, categoria, empresa, precoCusto, preco,
                precoAtacado, qtdMinAtacado, estoqueMinimo);
    }

    @Override
    public double getQuantidade() {
        return qtdMetros;
    }

    @Override
    public void setQuantidade(double quantidade) throws DadoInvalidoException {
        if (quantidade < 0) {
            throw new DadoInvalidoException("Quantidade não pode ser negativa.");
        }
        this.qtdMetros = quantidade;
    }

    @Override
    public String getUnidadeMedida() {
        return "M";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nQuantidade: " + getQuantidade() + " " + getUnidadeMedida();
    }
}