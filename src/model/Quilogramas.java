package model;

import exception.DadoInvalidoException;

public class Quilogramas extends Produto {

    private double qtdQuilogramas;

    public Quilogramas(String codigo, String nome, String descricao, String categoria, Empresa empresa,
            double precoCusto, double preco, double precoAtacado, double qtdMinAtacado,
            double estoqueMinimo) throws DadoInvalidoException {
        super(codigo, nome, descricao, categoria, empresa, precoCusto, preco,
                precoAtacado, qtdMinAtacado, estoqueMinimo);
    }

    @Override
    public double getQuantidade() {
        return qtdQuilogramas;
    }

    @Override
    public void setQuantidade(double quantidade) throws DadoInvalidoException {
        if (quantidade < 0) {
            throw new DadoInvalidoException("Quantidade não pode ser negativa.");
        }
        this.qtdQuilogramas = quantidade;
    }

    @Override
    public String getUnidadeMedida() {
        return "KG";
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nQuantidade: " + getQuantidade() + " " + getUnidadeMedida();
    }
}
