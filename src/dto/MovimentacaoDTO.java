package dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoDTO {
    private int id;
    private LocalDate data;
    private String cnpjEmpresa;
    private List<ItemMovimentacaoDTO> itens = new ArrayList<>();
    private double total;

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

    public String getCnpjEmpresa() {
        return cnpjEmpresa;
    }

    public void setCnpjEmpresa(String cnpjEmpresa) {
        this.cnpjEmpresa = cnpjEmpresa;
    }

    public List<ItemMovimentacaoDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemMovimentacaoDTO> itens) {
        this.itens = itens;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
    
    
}
