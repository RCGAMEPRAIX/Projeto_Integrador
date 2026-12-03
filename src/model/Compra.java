package model;

import exception.DadoInvalidoException;

public class Compra extends Movimentacao {

    public void aplicarNoEstoque() throws DadoInvalidoException {
        for (ItemMovimentacao item : getItens()) {
            item.getProduto().entrada(item.getQuantidade());
        }
    }

    @Override
    public String toString() {
        return "\n[COMPRA]" + super.toString();
    }
}
