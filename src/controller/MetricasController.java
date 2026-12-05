package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.ItemMovimentacao;
import model.Periodo;
import model.Produto;
import model.Venda;
import persistence.VendaDAO;
import util.Sessao;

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

    public double calcularFaturamento(Periodo periodo, LocalDate data) throws IOException {
        double faturamento = 0;
        for (Venda venda : vendasDoPeriodo(periodo, data)) {
            faturamento += venda.calcularTotal();
        }
        return faturamento;
    }

    public int calcularNumeroVendas(Periodo periodo, LocalDate data) throws IOException {
        return vendasDoPeriodo(periodo, data).size();
    }

    public double calcularTicketMedio(Periodo periodo, LocalDate data) throws IOException {
        int numeroVendas = calcularNumeroVendas(periodo, data);
        if (numeroVendas == 0) {
            return 0;
        }
        return calcularFaturamento(periodo, data) / numeroVendas;
    }

    public double calcularMediaDiaria(Periodo periodo, LocalDate data) throws IOException {
        List<Double> dias = unidadesPorDia(vendasDoPeriodo(periodo, data));
        if (dias.isEmpty()) {
            return 0;
        }
        double soma = 0;
        for (double unidades : dias) {
            soma += unidades;
        }
        return soma / dias.size();
    }

    public double calcularMediana(Periodo periodo, LocalDate data) throws IOException {
        List<Double> dias = unidadesPorDia(vendasDoPeriodo(periodo, data));
        if (dias.isEmpty()) {
            return 0;
        }
        Collections.sort(dias);
        int meio = dias.size() / 2;
        if (dias.size() % 2 == 0) {
            return (dias.get(meio - 1) + dias.get(meio)) / 2;
        }
        return dias.get(meio);
    }

    public double calcularDesvioPadrao(Periodo periodo, LocalDate data) throws IOException {
        List<Double> dias = unidadesPorDia(vendasDoPeriodo(periodo, data));
        if (dias.isEmpty()) {
            return 0;
        }
        double media = calcularMediaDiaria(periodo, data);
        double somaQuadrados = 0;
        for (double unidades : dias) {
            somaQuadrados += (unidades - media) * (unidades - media);
        }
        return Math.sqrt(somaQuadrados / dias.size());
    }

    public double calcularVariacao(Periodo periodo, LocalDate data) throws IOException {
        LocalDate dataAnterior;
        if (periodo == Periodo.SEMANA) {
            dataAnterior = data.minusWeeks(1);
        } else if (periodo == Periodo.TRIMESTRE) {
            dataAnterior = data.minusMonths(3);
        } else {
            dataAnterior = data.minusYears(1);
        }
        double atual = calcularTotalVendido(periodo, data);
        double anterior = calcularTotalVendido(periodo, dataAnterior);
        if (anterior == 0) {
            return Double.NaN;
        }
        return (atual - anterior) / anterior * 100;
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

    public Map<String, Double> faturamentoPorPeriodo(Periodo periodo, LocalDate inicio, LocalDate fim) throws IOException {
        Map<String, Double> faturamentos = new HashMap<>();
        for (Venda venda : vendasEntre(inicio, fim)) {
            String rotulo = rotuloPeriodo(periodo, venda.getData());
            faturamentos.put(rotulo, faturamentos.getOrDefault(rotulo, 0.0) + venda.calcularTotal());
        }
        return faturamentos;
    }

    public double calcularParticipacao(Produto produto, LocalDate inicio, LocalDate fim) throws IOException {
        double total = 0;
        double doProduto = 0;
        for (Venda venda : vendasEntre(inicio, fim)) {
            for (ItemMovimentacao item : venda.getItens()) {
                total += item.getQuantidade();
                if (item.getProduto().getCodigo().equals(produto.getCodigo())) {
                    doProduto += item.getQuantidade();
                }
            }
        }
        if (total == 0) {
            return 0;
        }
        return doProduto / total * 100;
    }

    public List<Produto> getProdutoMaisVendido(LocalDate inicio, LocalDate fim) throws IOException {
        Map<String, Double> unidades = new HashMap<>();
        Map<String, Produto> produtos = new HashMap<>();
        for (Venda venda : vendasEntre(inicio, fim)) {
            for (ItemMovimentacao item : venda.getItens()) {
                String codigo = item.getProduto().getCodigo();
                unidades.put(codigo, unidades.getOrDefault(codigo, 0.0) + item.getQuantidade());
                produtos.put(codigo, item.getProduto());
            }
        }
        double maior = 0;
        for (double total : unidades.values()) {
            if (total > maior) {
                maior = total;
            }
        }
        List<Produto> maisVendidos = new ArrayList<>();
        for (String codigo : unidades.keySet()) {
            if (unidades.get(codigo) == maior) {
                maisVendidos.add(produtos.get(codigo));
            }
        }
        return maisVendidos;
    }

    public List<String> getPeriodoMaiorVenda(Periodo periodo, LocalDate inicio, LocalDate fim) throws IOException {
        Map<String, Double> totais = agruparPorPeriodo(periodo, inicio, fim);
        double maior = 0;
        for (double total : totais.values()) {
            if (total > maior) {
                maior = total;
            }
        }
        List<String> periodos = new ArrayList<>();
        for (String rotulo : totais.keySet()) {
            if (totais.get(rotulo) == maior) {
                periodos.add(rotulo);
            }
        }
        return periodos;
    }

    public String rotuloPeriodo(Periodo periodo, LocalDate data) {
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
        String cnpjLogado = Sessao.getCnpjEmpresa();
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendaDAO.listar()) {
            boolean daEmpresa = cnpjLogado == null || venda.getEmpresa().getCnpj().equals(cnpjLogado);
            if (daEmpresa && rotuloPeriodo(periodo, venda.getData()).equals(rotulo)) {
                resultado.add(venda);
            }
        }
        return resultado;
    }

    private List<Double> unidadesPorDia(List<Venda> vendas) {
        Map<LocalDate, Double> porDia = new HashMap<>();
        for (Venda venda : vendas) {
            double unidades = 0;
            for (ItemMovimentacao item : venda.getItens()) {
                unidades += item.getQuantidade();
            }
            porDia.put(venda.getData(), porDia.getOrDefault(venda.getData(), 0.0) + unidades);
        }
        return new ArrayList<>(porDia.values());
    }

    private List<Venda> vendasEntre(LocalDate inicio, LocalDate fim) throws IOException {
        String cnpjLogado = Sessao.getCnpjEmpresa();
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendaDAO.listar()) {
            boolean daEmpresa = cnpjLogado == null || venda.getEmpresa().getCnpj().equals(cnpjLogado);
            if (daEmpresa && (inicio == null || !venda.getData().isBefore(inicio)) && (fim == null || !venda.getData().isAfter(fim))) {
                resultado.add(venda);
            }
        }
        return resultado;
    }
}
