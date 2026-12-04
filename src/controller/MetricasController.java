package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.ItemMovimentacao;
import model.Periodo;
import model.Venda;
import persistence.VendaDAO;

public class MetricasController {

    private VendaDAO vendaDAO = new VendaDAO();

    public VendaDAO getVendaDAO() {
        return this.vendaDAO;
    }

    public void setVendaDAO(VendaDAO vendaDAO) {
        this.vendaDAO = vendaDAO;
    }

    public double calcularTotalVendido(Periodo periodo, LocalDate data) throws IOException {
        double total = 0;
        for (Venda venda : vendasDoPeriodo(periodo, data)) {
            for (ItemMovimentacao item : venda.getItens()) {
                total += item.getQuantidade();
            }
        }
        return total;
    }

    public Map<String, Double> agruparPorPeriodo(Periodo periodo, LocalDate inicio, LocalDate fim) throws IOException {
        Map<String, Double> totais = new HashMap<>();
        for (Venda venda : vendasEntre(inicio, fim)) {
            String rotulo = rotuloPeriodo(periodo, venda.getData());
            double unidades = 0;
            for (ItemMovimentacao item : venda.getItens()) {
                unidades += item.getQuantidade();
            }
            totais.put(rotulo, totais.getOrDefault(rotulo, 0.0) + unidades);
        }
        return totais;
    }

    private String rotuloPeriodo(Periodo periodo, LocalDate data) {
        if (periodo == Periodo.SEMANA) {
            int semana = data.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            int ano = data.get(IsoFields.WEEK_BASED_YEAR);
            return "Semana " + semana + "/" + ano;
        } else if (periodo == Periodo.TRIMESTRE) {
            int trimestre = (data.getMonthValue() - 1) / 3 + 1;
            return trimestre + "º trimestre/" + data.getYear();
        } else {
            return String.valueOf(data.getYear());
        }
    }

    private List<Venda> vendasDoPeriodo(Periodo periodo, LocalDate data) throws IOException {
        String rotulo = rotuloPeriodo(periodo, data);
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendaDAO.listar()) {
            if (rotuloPeriodo(periodo, venda.getData()).equals(rotulo)) {
                resultado.add(venda);
            }
        }
        return resultado;
    }

    private List<Venda> vendasEntre(LocalDate inicio, LocalDate fim) throws IOException {
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendaDAO.listar()) {
            if (!venda.getData().isBefore(inicio) && !venda.getData().isAfter(fim)) {
                resultado.add(venda);
            }
        }
        return resultado;
    }
}
