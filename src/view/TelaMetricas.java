/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.*;
import model.Periodo;
import model.Produto;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 *
 * @author Igor de Carles
 */
public class TelaMetricas extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(TelaMetricas.class.getName());
    private MetricasController controller = new MetricasController();

    /**
     * Creates new form TelaMetricas
     */
    public TelaMetricas() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    public void voltar (){
        TelaPrincipal telaPrincipal = new TelaPrincipal();
        telaPrincipal.setVisible(true);
        this.dispose();
    }

    public MetricasController getController() {
        return this.controller;
    }

    public void setController(MetricasController controller) {
        this.controller = controller;
    }

    public void calcularMetricas() {
        Periodo periodo = (Periodo) jComboBox_Periodo.getSelectedItem();
        LocalDate data = LocalDate.now();
        String textoData = jTextField_Data.getText().trim();
        if (!textoData.isEmpty()) {
            try {
                data = LocalDate.parse(textoData, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException e) {
                mostrarMensagem("Data inválida. Use o formato dd/mm/aaaa.");
                return;
            }
        }
        try {
            if (controller.calcularNumeroVendas(periodo, data) == 0) {
                javax.swing.table.DefaultTableModel vazio = (javax.swing.table.DefaultTableModel) jTable_Metricas.getModel();
                vazio.setRowCount(0);
                jLabel_Faturamento.setText("Faturamento: R$ " + formatar(0));
                mostrarMensagem("Nenhuma venda registrada no período.");
                atualizarTabela();
                return;
            }
            double faturamento = controller.calcularFaturamento(periodo, data);
            double variacao = controller.calcularVariacao(periodo, data);
            String textoVariacao;
            if (Double.isNaN(variacao)) {
                textoVariacao = "Sem base de comparação";
            } else {
                textoVariacao = String.format("%+.1f%%", variacao).replace(".", ",");
            }
            javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jTable_Metricas.getModel();
            modelo.setRowCount(0);
            modelo.addRow(new Object[]{"Total vendido (unidades)", formatar(controller.calcularTotalVendido(periodo, data))});
            modelo.addRow(new Object[]{"Faturamento (R$)", formatar(faturamento)});
            modelo.addRow(new Object[]{"Número de vendas", controller.calcularNumeroVendas(periodo, data)});
            modelo.addRow(new Object[]{"Ticket médio (R$)", formatar(controller.calcularTicketMedio(periodo, data))});
            modelo.addRow(new Object[]{"Média diária (unidades)", formatar(controller.calcularMediaDiaria(periodo, data))});
            modelo.addRow(new Object[]{"Mediana diária (unidades)", formatar(controller.calcularMediana(periodo, data))});
            modelo.addRow(new Object[]{"Desvio padrão (unidades)", formatar(controller.calcularDesvioPadrao(periodo, data))});
            modelo.addRow(new Object[]{"Variação", textoVariacao});
            jLabel_Faturamento.setText("Faturamento: R$ " + formatar(faturamento));
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de vendas.");
            return;
        }
        atualizarTabela();
    }

    public void atualizarTabela() {
        Periodo periodo = (Periodo) jComboBox_Periodo.getSelectedItem();
        LocalDate inicio = LocalDate.now().withDayOfYear(1);
        LocalDate fim = LocalDate.now();
        LocalDate filtroInicio = null;
        LocalDate filtroFim = null;
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            if (!jTextField_DataInicio.getText().trim().isEmpty()) {
                filtroInicio = LocalDate.parse(jTextField_DataInicio.getText().trim(), formato);
                inicio = filtroInicio;
            }
            if (!jTextField_DataFim.getText().trim().isEmpty()) {
                filtroFim = LocalDate.parse(jTextField_DataFim.getText().trim(), formato);
                fim = filtroFim;
            }
        } catch (DateTimeParseException e) {
            mostrarMensagem("Data inválida em De/Até. Use o formato dd/mm/aaaa.");
            return;
        }
        if (inicio.isAfter(fim)) {
            mostrarMensagem("A data De não pode ser depois da data Até.");
            return;
        }
        try {
            List<Produto> maisVendidos = controller.getProdutoMaisVendido(filtroInicio, filtroFim);
            if (maisVendidos.isEmpty()) {
                jLabel_MaisVendido.setText("Produto mais vendido: Nenhuma venda registrada no período");
                jLabel_MaiorPeriodo.setText("Período de maior venda: Nenhuma venda registrada no período");
            } else {
                Map<String, Double> unidades = controller.agruparPorPeriodo(periodo, filtroInicio, filtroFim);
                Map<String, Double> faturamentos = controller.faturamentoPorPeriodo(periodo, filtroInicio, filtroFim);
                double totalUnidades = 0;
                for (double u : unidades.values()) {
                    totalUnidades += u;
                }
                String textoProdutos = "";
                for (Produto produto : maisVendidos) {
                    double participacao = controller.calcularParticipacao(produto, filtroInicio, filtroFim);
                    if (!textoProdutos.isEmpty()) {
                        textoProdutos += "; ";
                    }
                    textoProdutos += produto.getNome() + " (código " + produto.getCodigo() + ") - "
                            + formatar(totalUnidades * participacao / 100) + " unidades - "
                            + String.format("%.1f%%", participacao).replace(".", ",");
                }
                jLabel_MaisVendido.setText("Produto mais vendido: " + textoProdutos);
                String textoPeriodos = "";
                for (String rotulo : controller.getPeriodoMaiorVenda(periodo, filtroInicio, filtroFim)) {
                    if (!textoPeriodos.isEmpty()) {
                        textoPeriodos += "; ";
                    }
                    textoPeriodos += rotulo + " - " + formatar(unidades.get(rotulo)) + " unidades - R$ "
                            + formatar(faturamentos.get(rotulo));
                }
                jLabel_MaiorPeriodo.setText("Período de maior venda: " + textoPeriodos);
            }
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de vendas.");
            return;
        }
        if (periodo == Periodo.SEMANA) {
            inicio = inicio.with(DayOfWeek.MONDAY);
        } else if (periodo == Periodo.TRIMESTRE) {
            inicio = inicio.withMonth((inicio.getMonthValue() - 1) / 3 * 3 + 1).withDayOfMonth(1);
        } else {
            inicio = inicio.withDayOfYear(1);
        }
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jTable_Periodos.getModel();
        modelo.setRowCount(0);
        try {
            LocalDate passo = inicio;
            while (!passo.isAfter(fim)) {
                double variacao = controller.calcularVariacao(periodo, passo);
                String textoVariacao;
                if (Double.isNaN(variacao)) {
                    textoVariacao = "Sem base de comparação";
                } else {
                    textoVariacao = String.format("%+.1f%%", variacao).replace(".", ",");
                }
                modelo.addRow(new Object[]{
                    controller.rotuloPeriodo(periodo, passo),
                    controller.calcularNumeroVendas(periodo, passo),
                    formatar(controller.calcularTotalVendido(periodo, passo)),
                    formatar(controller.calcularFaturamento(periodo, passo)),
                    textoVariacao
                });
                if (periodo == Periodo.SEMANA) {
                    passo = passo.plusWeeks(1);
                } else if (periodo == Periodo.TRIMESTRE) {
                    passo = passo.plusMonths(3);
                } else {
                    passo = passo.plusYears(1);
                }
            }
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de vendas.");
        }
    }

    public void mostrarMensagem(String mensagem) {
        javax.swing.JOptionPane.showMessageDialog(this, mensagem);
    }

    private String formatar(double valor) {
        return String.format("%.2f", valor).replace(".", ",");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        this.setResizable(false);

        jPanel1 = new javax.swing.JPanel();
        jLabel_Titulo = new javax.swing.JLabel();
        jLabel_Periodo = new javax.swing.JLabel();
        jComboBox_Periodo = new javax.swing.JComboBox<>();
        jLabel_Data = new javax.swing.JLabel();
        jTextField_Data = new javax.swing.JTextField();
        jButton_Calcular = new javax.swing.JButton();
        jLabel_DataInfo = new javax.swing.JLabel();
        jLabel_Faturamento = new javax.swing.JLabel();
        jLabel_MaisVendido = new javax.swing.JLabel();
        jLabel_MaiorPeriodo = new javax.swing.JLabel();
        jScrollPane_Metricas = new javax.swing.JScrollPane();
        jTable_Metricas = new javax.swing.JTable();
        jLabel_SecaoPeriodos = new javax.swing.JLabel();
        jLabel_DataInicio = new javax.swing.JLabel();
        jTextField_DataInicio = new javax.swing.JTextField();
        jLabel_DataFim = new javax.swing.JLabel();
        jTextField_DataFim = new javax.swing.JTextField();
        jScrollPane_Periodos = new javax.swing.JScrollPane();
        jTable_Periodos = new javax.swing.JTable();
        jButton_Voltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel_Titulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel_Titulo.setText("Métricas de Vendas");

        jLabel_Periodo.setText("Período:");

        jComboBox_Periodo.setModel(new javax.swing.DefaultComboBoxModel<>(Periodo.values()));

        jLabel_Data.setText("Data de referência:");

        jButton_Calcular.setText("Calcular");
        jButton_Calcular.addActionListener(this::jButton_CalcularActionPerformed);

        jLabel_DataInfo.setForeground(new java.awt.Color(90, 90, 90));
        jLabel_DataInfo.setText("Data no formato dd/mm/aaaa. Em branco = hoje.");

        jLabel_Faturamento.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_Faturamento.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_Faturamento.setText("Faturamento: R$ 0,00");

        jLabel_MaisVendido.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel_MaisVendido.setText("Produto mais vendido: —");

        jLabel_MaiorPeriodo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel_MaiorPeriodo.setText("Período de maior venda: —");

        jTable_Metricas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Métrica", "Valor"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable_Metricas.getTableHeader().setReorderingAllowed(false);
        jScrollPane_Metricas.setViewportView(jTable_Metricas);

        jLabel_SecaoPeriodos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_SecaoPeriodos.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_SecaoPeriodos.setText("Comparar períodos");

        jLabel_DataInicio.setText("De:");

        jLabel_DataFim.setText("Até:");

        jTable_Periodos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Período", "Vendas", "Unidades", "Faturamento (R$)", "Variação"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable_Periodos.getTableHeader().setReorderingAllowed(false);
        jScrollPane_Periodos.setViewportView(jTable_Periodos);

        jButton_Voltar.setBackground(new java.awt.Color(255, 0, 0));
        jButton_Voltar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton_Voltar.setForeground(new java.awt.Color(255, 255, 255));
        jButton_Voltar.setText("Voltar");
        jButton_Voltar.addActionListener(this::jButton_VoltarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane_Metricas, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel_DataInicio)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField_DataInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel_DataFim)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField_DataFim, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton_Voltar))
                    .addComponent(jScrollPane_Periodos, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel_Titulo)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel_Periodo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jComboBox_Periodo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel_Data)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_Data, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton_Calcular, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel_DataInfo)
                            .addComponent(jLabel_Faturamento)
                            .addComponent(jLabel_MaisVendido)
                            .addComponent(jLabel_MaiorPeriodo)
                            .addComponent(jLabel_SecaoPeriodos))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel_Titulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_Periodo)
                    .addComponent(jComboBox_Periodo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_Data)
                    .addComponent(jTextField_Data, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton_Calcular))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_DataInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel_Faturamento)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_MaisVendido)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_MaiorPeriodo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane_Metricas, javax.swing.GroupLayout.DEFAULT_SIZE, 179, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel_SecaoPeriodos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_DataInicio)
                    .addComponent(jTextField_DataInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_DataFim)
                    .addComponent(jTextField_DataFim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton_Voltar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane_Periodos, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton_CalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_CalcularActionPerformed
        calcularMetricas();
    }//GEN-LAST:event_jButton_CalcularActionPerformed

    private void jButton_VoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_VoltarActionPerformed
        voltar();
    }//GEN-LAST:event_jButton_VoltarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaMetricas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_Calcular;
    private javax.swing.JButton jButton_Voltar;
    private javax.swing.JComboBox<Periodo> jComboBox_Periodo;
    private javax.swing.JLabel jLabel_Data;
    private javax.swing.JLabel jLabel_DataFim;
    private javax.swing.JLabel jLabel_DataInfo;
    private javax.swing.JLabel jLabel_DataInicio;
    private javax.swing.JLabel jLabel_Faturamento;
    private javax.swing.JLabel jLabel_MaiorPeriodo;
    private javax.swing.JLabel jLabel_MaisVendido;
    private javax.swing.JLabel jLabel_Periodo;
    private javax.swing.JLabel jLabel_SecaoPeriodos;
    private javax.swing.JLabel jLabel_Titulo;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane_Metricas;
    private javax.swing.JScrollPane jScrollPane_Periodos;
    private javax.swing.JTable jTable_Metricas;
    private javax.swing.JTable jTable_Periodos;
    private javax.swing.JTextField jTextField_Data;
    private javax.swing.JTextField jTextField_DataFim;
    private javax.swing.JTextField jTextField_DataInicio;
    // End of variables declaration//GEN-END:variables
}
