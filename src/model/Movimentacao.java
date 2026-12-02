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

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public List<ItemMovimentacao> getItens() {
        return itens;
    }

    public void setItens(List<ItemMovimentacao> itens) {
        this.itens = itens;
    }

    @Override
    public String toString() {
        String texto = "\nId: " + id
                + "\nData: " + data
                + "\nEmpresa=" + empresa
                + "\nItens:";
        for (ItemMovimentacao item : itens) {
            texto += item;
        }
        return texto;
    }
}
