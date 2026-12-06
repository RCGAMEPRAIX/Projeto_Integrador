/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.*;
import dto.ItemMovimentacaoDTO;
import dto.MovimentacaoDTO;
import dto.ProdutoDTO;
import exception.DadoInvalidoException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Igor de Carles
 */
public class TelaHistorico extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(TelaHistorico.class.getName());
    private MovimentacaoController controller = new MovimentacaoController();
    private List<MovimentacaoDTO> vendas = new ArrayList<>();

    /**
     * Creates new form TelaHistorico
     */
    public TelaHistorico() {
        initComponents();
        setLocationRelativeTo(null);
        ProdutoController produtoController = new ProdutoController();
        try {
            for (ProdutoDTO p : produtoController.listar()) {
                jComboBox_Produto.addItem(p.getCodigo() + " - " + p.getNome());
            }
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de produtos.");
        }
        filtrarHistorico();
    }

    public void voltar (){
        TelaPrincipal telaPrincipal = new TelaPrincipal();
        telaPrincipal.setVisible(true);
        this.dispose();
    }

    public MovimentacaoController getController() {
        return this.controller;
    }

    public void setController(MovimentacaoController controller) {
        this.controller = controller;
    }

    public void filtrarHistorico() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        LocalDate inicio = null;
        LocalDate fim = null;
        String codigo = null;
        try {
            if (!jTextField_DataInicio.getText().trim().isEmpty()) {
                inicio = LocalDate.parse(jTextField_DataInicio.getText().trim(), formato);
            }
            if (!jTextField_DataFim.getText().trim().isEmpty()) {
                fim = LocalDate.parse(jTextField_DataFim.getText().trim(), formato);
            }
        } catch (DateTimeParseException e) {
            mostrarMensagem("Data inválida. Use o formato dd/mm/aaaa.");
            return;
        }
        if (jComboBox_Produto.getSelectedIndex() > 0) {
            codigo = jComboBox_Produto.getSelectedItem().toString().split(" - ")[0];
        }
        try {
            vendas = controller.listarVendas(inicio, fim, codigo);
        } catch (DadoInvalidoException e) {
            mostrarMensagem(e.getMessage());
            return;
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de vendas.");
            return;
        }
        DefaultTableModel modelo = (DefaultTableModel) jTable_Vendas.getModel();
        modelo.setRowCount(0);
        ((DefaultTableModel) jTable_Detalhes.getModel()).setRowCount(0);
        jLabel_Detalhes.setText("Clique em uma venda para ver os itens.");
        for (MovimentacaoDTO venda : vendas) {
            modelo.addRow(new Object[]{
                venda.getId(),
                venda.getData().format(formato),
                venda.getItens().size(),
                formatar(venda.getTotal())
            });
        }
        atualizarResumo();
        if (vendas.isEmpty()) {
            mostrarMensagem("Nenhuma venda encontrada para os filtros informados");
        }
        // lista as vendas da empresa logada no período e no produto escolhidos (RF10)
    }

    public void limparFiltros() {
        jTextField_DataInicio.setText("");
        jTextField_DataFim.setText("");
        jComboBox_Produto.setSelectedIndex(0);
        filtrarHistorico();
        // apaga as datas, volta o produto para "Todos" e mostra todas as vendas
    }

    public void mostrarDetalhes() {
        int linha = jTable_Vendas.getSelectedRow();
        if (linha < 0) {
            return;
        }
        MovimentacaoDTO venda = vendas.get(linha);
        DefaultTableModel modelo = (DefaultTableModel) jTable_Detalhes.getModel();
        modelo.setRowCount(0);
        for (ItemMovimentacaoDTO item : venda.getItens()) {
            double quantidade = item.getQuantidade();
            String qtdTexto = quantidade == Math.floor(quantidade)
                    ? String.valueOf((long) quantidade)
                    : String.valueOf(quantidade).replace(".", ",");
            modelo.addRow(new Object[]{
                item.getCodigoProduto(),
                item.getNomeProduto(),
                item.getUnidadeMedida(),
                qtdTexto,
                formatar(item.getPrecoUnitario()),
                formatar(item.getSubtotal())
            });
        }
        jLabel_Detalhes.setText("Itens da venda nº " + venda.getId());
        // mostra na jTable_Detalhes os itens da venda selecionada na jTable_Vendas
    }

    public void atualizarResumo() {
        double unidades = 0;
        double faturamento = 0;
        for (MovimentacaoDTO venda : vendas) {
            faturamento += venda.getTotal();
            for (ItemMovimentacaoDTO item : venda.getItens()) {
                unidades += item.getQuantidade();
            }
        }
        String unidadesTexto = unidades == Math.floor(unidades)
                ? String.valueOf((long) unidades)
                : String.valueOf(unidades).replace(".", ",");
        jLabel_Resumo.setText(vendas.size() + " vendas · " + unidadesTexto + " unidades · Faturamento: R$ " + formatar(faturamento));
        // atualiza o jLabel_Resumo com o número de vendas, as unidades e o faturamento listados
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
        // mostra uma mensagem para o usuário pelo JOptionPane
    }

    private String formatar(double valor) {
        return String.format("%.2f", valor).replace(".", ",");
        // transforma um número em texto no formato brasileiro, com vírgula e duas casas decimais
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
        jLabel_DataInicio = new javax.swing.JLabel();
        jTextField_DataInicio = new javax.swing.JTextField();
        jLabel_DataFim = new javax.swing.JLabel();
        jTextField_DataFim = new javax.swing.JTextField();
        jLabel_Produto = new javax.swing.JLabel();
        jComboBox_Produto = new javax.swing.JComboBox<>();
        jButton_Filtrar = new javax.swing.JButton();
        jButton_LimparFiltros = new javax.swing.JButton();
        jLabel_DataInfo = new javax.swing.JLabel();
        jScrollPane_Vendas = new javax.swing.JScrollPane();
        jTable_Vendas = new javax.swing.JTable();
        jLabel_Detalhes = new javax.swing.JLabel();
        jScrollPane_Detalhes = new javax.swing.JScrollPane();
        jTable_Detalhes = new javax.swing.JTable();
        jLabel_Resumo = new javax.swing.JLabel();
        jButton_Voltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel_Titulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel_Titulo.setText("Histórico de Vendas");

        jLabel_DataInicio.setText("De:");

        jLabel_DataFim.setText("Até:");

        jLabel_Produto.setText("Produto:");

        jComboBox_Produto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos" }));

        jButton_Filtrar.setText("Filtrar");
        jButton_Filtrar.addActionListener(this::jButton_FiltrarActionPerformed);

        jButton_LimparFiltros.setText("Limpar filtros");
        jButton_LimparFiltros.addActionListener(this::jButton_LimparFiltrosActionPerformed);

        jLabel_DataInfo.setForeground(new java.awt.Color(90, 90, 90));
        jLabel_DataInfo.setText("Datas no formato dd/mm/aaaa. Em branco = sem limite.");

        jTable_Vendas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nº", "Data", "Itens", "Total (R$)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable_Vendas.getTableHeader().setReorderingAllowed(false);
        jTable_Vendas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable_VendasMouseClicked(evt);
            }
        });
        jScrollPane_Vendas.setViewportView(jTable_Vendas);

        jLabel_Detalhes.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel_Detalhes.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_Detalhes.setText("Clique em uma venda para ver os itens.");

        jTable_Detalhes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Produto", "Un.", "Quantidade", "Preço unit. (R$)", "Subtotal (R$)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable_Detalhes.getTableHeader().setReorderingAllowed(false);
        jScrollPane_Detalhes.setViewportView(jTable_Detalhes);

        jLabel_Resumo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_Resumo.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_Resumo.setText("0 vendas · 0 unidades · Faturamento: R$ 0,00");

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
                    .addComponent(jScrollPane_Vendas, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                    .addComponent(jScrollPane_Detalhes, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel_Resumo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton_Voltar))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel_Titulo)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel_DataInicio)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_DataInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel_DataFim)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_DataFim, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel_Produto)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jComboBox_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton_Filtrar, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton_LimparFiltros, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel_DataInfo)
                            .addComponent(jLabel_Detalhes))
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
                    .addComponent(jLabel_DataInicio)
                    .addComponent(jTextField_DataInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_DataFim)
                    .addComponent(jTextField_DataFim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_Produto)
                    .addComponent(jComboBox_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton_Filtrar)
                    .addComponent(jButton_LimparFiltros))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_DataInfo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane_Vendas, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel_Detalhes)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane_Detalhes, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel_Resumo))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton_Voltar)))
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

    private void jButton_FiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_FiltrarActionPerformed
        filtrarHistorico();
    }//GEN-LAST:event_jButton_FiltrarActionPerformed

    private void jButton_LimparFiltrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_LimparFiltrosActionPerformed
        limparFiltros();
    }//GEN-LAST:event_jButton_LimparFiltrosActionPerformed

    private void jTable_VendasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable_VendasMouseClicked
        mostrarDetalhes();
    }//GEN-LAST:event_jTable_VendasMouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new TelaHistorico().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_Filtrar;
    private javax.swing.JButton jButton_LimparFiltros;
    private javax.swing.JButton jButton_Voltar;
    private javax.swing.JComboBox<String> jComboBox_Produto;
    private javax.swing.JLabel jLabel_DataFim;
    private javax.swing.JLabel jLabel_DataInfo;
    private javax.swing.JLabel jLabel_DataInicio;
    private javax.swing.JLabel jLabel_Detalhes;
    private javax.swing.JLabel jLabel_Produto;
    private javax.swing.JLabel jLabel_Resumo;
    private javax.swing.JLabel jLabel_Titulo;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane_Detalhes;
    private javax.swing.JScrollPane jScrollPane_Vendas;
    private javax.swing.JTable jTable_Detalhes;
    private javax.swing.JTable jTable_Vendas;
    private javax.swing.JTextField jTextField_DataFim;
    private javax.swing.JTextField jTextField_DataInicio;
    // End of variables declaration//GEN-END:variables
}
