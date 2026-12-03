package model;

import exception.DadoInvalidoException;
import exception.EstoqueInsuficienteException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Movimentacao {

    private int id;
    private LocalDate data;
    private Empresa empresa;
    private List<ItemMovimentacao> itens = new ArrayList<>();

    public abstract void aplicarNoEstoque() throws EstoqueInsuficienteException, DadoInvalidoException;

    public void adicionarItem(ItemMovimentacao item) {
        itens.add(item);
    }

    public void removerItem(ItemMovimentacao item) {
        itens.remove(item);
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemMovimentacao item : itens) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) throws DadoInvalidoException {
        if (data == null) {
            throw new DadoInvalidoException("Data não informada");
        }
        this.data = data;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) throws DadoInvalidoException {
        if (empresa == null) {
            throw new DadoInvalidoException("Movimentação precisa estar ligada a uma empresa.");
        }
        this.empresa = empresa;
    }

    public List<ItemMovimentacao> getItens() {
        return itens;
    }

    public void setItens(List<ItemMovimentacao> itens) throws DadoInvalidoException {
        if (itens == null) {
            throw new DadoInvalidoException("Lista de itens não informada.");
        }
        this.itens = itens;
    }

    @Override
    public String toString() {
        String texto = "\n===MOVIMENTAÇÃO==="
                + "\nId: " + id
                + "\nData: " + data
                + "\nEmpresa: " + (empresa != null ? empresa.getCnpj() : "não informada")
                + "\nItens: " + itens.size();
        for (ItemMovimentacao item : itens) {
            texto += item.toString();
        }
        texto += "\nTotal: " + calcularTotal();
        return texto;
    }
}
