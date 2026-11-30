package model;

import exception.DadoInvalidoException;

public class Litros extends Produto {

    private double qtdLitros;

    public Litros(String codigo, String nome, String descricao, String categoria, Empresa empresa,
            double precoCusto, double preco, double precoAtacado, double qtdMinAtacado,
            double estoqueMinimo) throws DadoInvalidoException {
        super(codigo, nome, descricao, categoria, empresa, precoCusto, preco,
                precoAtacado, qtdMinAtacado, estoqueMinimo);
    }

    @Override
    public double getQuantidade() {
        return qtdLitros;
    }

    @Override
    public void setQuantidade(double quantidade) throws DadoInvalidoException {
        if (quantidade < 0) {
            throw new DadoInvalidoException("Quantidade não pode ser negativa.");
        }
        this.qtdLitros = quantidade;
    }

    @Override
    public String getUnidadeMedida() {
        return "L";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nQuantidade: " + getQuantidade() + " " + getUnidadeMedida();
    }
}