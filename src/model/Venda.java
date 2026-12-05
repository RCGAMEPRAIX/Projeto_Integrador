package model;

import exception.DadoInvalidoException;
import exception.EstoqueInsuficienteException;

public class Venda extends Movimentacao {

    public void validarSaldo() throws EstoqueInsuficienteException {
        for (ItemMovimentacao item : getItens()) {
            Produto produto = item.getProduto();
            if (item.getQuantidade() > produto.getQuantidade()) {
                throw new EstoqueInsuficienteException("Estoque insuficiente para " + produto.getNome() + ".", produto.getQuantidade());
            }
        }
    }

    @Override
    public void aplicarNoEstoque() throws EstoqueInsuficienteException, DadoInvalidoException {
        validarSaldo();
        for (ItemMovimentacao item : getItens()) {
            item.getProduto().saida(item.getQuantidade());
        }
    }

    @Override
    public String toString() {
        return "\n=====VENDA====="
                + super.toString()
                + "\nTotal: " + calcularTotal();
    }
}
