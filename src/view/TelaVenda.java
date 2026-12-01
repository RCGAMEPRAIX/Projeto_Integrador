/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.*;
import dto.ProdutoDTO;
import exception.DadoInvalidoException;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author nicka
 */
public class TelaVenda extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(TelaVenda.class.getName());
    private MovimentacaoController controller = new MovimentacaoController();

    /**
     * Creates new form TelaVenda
     */
    public TelaVenda() {
        initComponents();
    }

    public MovimentacaoController getController() {
        return this.controller;
    }

    public void setController(MovimentacaoController controller) {
        this.controller = controller;
    }

    public void adicionarItem() {
        // adicionar itens no jTable_Itens
    }

    public void alterarQuantidade() {
        // altera quantidade de itens que vão adicionar no jTable_Itens
    }

    public void removerItem() {
        // remove algum item no jTable_Itens
    }

    public void atualizarTotal(){
        //recalcula o valor total da venda e atualiza no jLabel_Total
        DefaultTableModel modelo = (DefaultTableModel) jTable_Itens.getModel();
        NumberFormat leitor = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));
        double total = 0;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            try {
                // coluna 7 = "Subtotal (R$)"
                total += leitor.parse(modelo.getValueAt(i, 7).toString()).doubleValue();
            } catch (ParseException e) {
                mostrarMensagem("Não foi possível ler o subtotal da linha " + (i + 1) + ".");
            }
        }
        jLabel_Total.setText("Total: R$ " + formatar(total));
    }

    public void confirmarVenda(){
        //encerra e confirma a venda
    }

    public void cancelarVenda(){
        TelaPrincipal telaPrincipal = new TelaPrincipal();
        telaPrincipal.setVisible(true);
        this.dispose();
        //cancela venda e retorna para a tela principal
    }

    public void limparCampos(){
        //apaga as informacoes dos campos jComboBox_Produto e jTextField_Quantidade para o proximo item
    }

    public void mostrarMensagem(String mensagem){
        //mostra uma mensagem para o usuario pelo JOptionPane
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private void colocarItem(String codigo, double quantidade, int linha){
        //escreve um item na tabela da venda: ou cria uma linha nova, ou reescreve uma linha que já existe
        //linha = -1 cria uma linha nova; linha >= 0 reescreve essa linha (usado ao alterar a quantidade)
        //RF14: o preço é recalculado a cada chamada, então o item entra ou sai do atacado conforme a quantidade
        ProdutoController produtoController = new ProdutoController();
        try {
            ProdutoDTO produto = produtoController.buscar(codigo);
            if (produto == null) {
                mostrarMensagem("Produto não encontrado.");
                return;
            }
            double precoAplicado = produtoController.calcularPreco(codigo, quantidade); // RN07, via Produto.precoPara
            double precoVarejo = produto.getPreco();
            boolean atacado = precoAplicado < precoVarejo;
            double economia = (precoVarejo - precoAplicado) * quantidade;
            double subtotal = precoAplicado * quantidade;

            String qtdTexto = quantidade == Math.floor(quantidade)
                    ? String.valueOf((long) quantidade)
                    : String.valueOf(quantidade).replace(".", ",");

            Object[] dados = {
                produto.getCodigo(),
                produto.getNome(),
                produto.getUnidadeMedida(),
                qtdTexto,
                formatar(precoAplicado),
                atacado ? "Atacado" : "Varejo",
                atacado ? formatar(economia) : "-",
                formatar(subtotal)
            };

            DefaultTableModel modelo = (DefaultTableModel) jTable_Itens.getModel();
            if (linha < 0) {
                modelo.addRow(dados);
            } else {
                for (int coluna = 0; coluna < dados.length; coluna++) {
                    modelo.setValueAt(dados[coluna], linha, coluna);
                }
            }
            atualizarTotal();
        } catch (DadoInvalidoException | IOException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    private String formatar(double valor){
        //Ele transforma um número no texto que aparece na tela, no formato brasileiro, com vírgula e duas casas decimais
        DecimalFormat formato = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("pt-BR")));
        return formato.format(valor);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel_Empresa = new javax.swing.JLabel();
        jButton_Remover = new javax.swing.JButton();
        jButton_Cancelar = new javax.swing.JButton();
        jLabel_Produto = new javax.swing.JLabel();
        jLabel_Total = new javax.swing.JLabel();
        jComboBox_Produto = new javax.swing.JComboBox<>();
        jButton_Confirmar = new javax.swing.JButton();
        jLabel_Quantidade = new javax.swing.JLabel();
        jTextField_Quantidade = new javax.swing.JTextField();
        jButton_Adicionar = new javax.swing.JButton();
        jButton_AlterarQtd = new javax.swing.JButton();
        jScrollPane_Itens = new javax.swing.JScrollPane();
        jTable_Itens = new javax.swing.JTable();
        jLabel_Titulo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel_Empresa.setText("Empresa");

        jButton_Remover.setText("Remover item");
        jButton_Remover.addActionListener(this::jButton_RemoverActionPerformed);

        jButton_Cancelar.setBackground(new java.awt.Color(255, 0, 0));
        jButton_Cancelar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton_Cancelar.setForeground(new java.awt.Color(255, 255, 255));
        jButton_Cancelar.setText("Cancelar venda");
        jButton_Cancelar.addActionListener(this::jButton_CancelarActionPerformed);

        jLabel_Produto.setText("Produto:");

        jLabel_Total.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel_Total.setForeground(new java.awt.Color(0, 255, 0));
        jLabel_Total.setText("Total: R$ 0,00");

        jComboBox_Produto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(produtos)" }));

        jButton_Confirmar.setText("Confirmar venda");
        jButton_Confirmar.addActionListener(this::jButton_ConfirmarActionPerformed);

        jLabel_Quantidade.setText("Quantidade:");

        jButton_Adicionar.setText("Adicionar item");
        jButton_Adicionar.addActionListener(this::jButton_AdicionarActionPerformed);

        jButton_AlterarQtd.setText("Alterar quantidade");
        jButton_AlterarQtd.addActionListener(this::jButton_AlterarQtdActionPerformed);

        jTable_Itens.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Produto", "Un.", "Quantidade", "Preço unit. (R$)", "Preço", "Economia (R$)", "Subtotal (R$)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable_Itens.getTableHeader().setReorderingAllowed(false);
        jScrollPane_Itens.setViewportView(jTable_Itens);

        jLabel_Titulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel_Titulo.setText("Registrar Venda (saída do estoque)");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane_Itens)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jButton_Remover, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(224, 224, 224)
                        .addComponent(jButton_Confirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel_Total)
                        .addGap(188, 188, 188))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel_Titulo)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel_Produto)
                                .addGap(7, 7, 7)
                                .addComponent(jComboBox_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel_Quantidade)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField_Quantidade, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton_Adicionar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton_AlterarQtd, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel_Empresa))
                        .addGap(0, 18, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel_Titulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel_Empresa)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_Produto)
                    .addComponent(jComboBox_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_Quantidade)
                    .addComponent(jTextField_Quantidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton_Adicionar)
                    .addComponent(jButton_AlterarQtd))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane_Itens, javax.swing.GroupLayout.DEFAULT_SIZE, 122, Short.MAX_VALUE)
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton_Remover)
                    .addComponent(jButton_Cancelar)
                    .addComponent(jLabel_Total)
                    .addComponent(jButton_Confirmar))
                .addContainerGap())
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

    private void jButton_RemoverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_RemoverActionPerformed
        removerItem();
    }//GEN-LAST:event_jButton_RemoverActionPerformed

    private void jButton_CancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_CancelarActionPerformed
        cancelarVenda();
    }//GEN-LAST:event_jButton_CancelarActionPerformed

    private void jButton_ConfirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_ConfirmarActionPerformed
        confirmarVenda();
    }//GEN-LAST:event_jButton_ConfirmarActionPerformed

    private void jButton_AdicionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_AdicionarActionPerformed
        adicionarItem();
    }//GEN-LAST:event_jButton_AdicionarActionPerformed

    private void jButton_AlterarQtdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_AlterarQtdActionPerformed
        alterarQuantidade();
    }//GEN-LAST:event_jButton_AlterarQtdActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /*
         * If Nimbus (introduced in Java SE 6) is not available, stay with the default
         * look and feel.
         * For details see
         * http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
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
        // </editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaVenda().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_Adicionar;
    private javax.swing.JButton jButton_AlterarQtd;
    private javax.swing.JButton jButton_Cancelar;
    private javax.swing.JButton jButton_Confirmar;
    private javax.swing.JButton jButton_Remover;
    private javax.swing.JComboBox<String> jComboBox_Produto;
    private javax.swing.JLabel jLabel_Empresa;
    private javax.swing.JLabel jLabel_Produto;
    private javax.swing.JLabel jLabel_Quantidade;
    private javax.swing.JLabel jLabel_Titulo;
    private javax.swing.JLabel jLabel_Total;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane_Itens;
    private javax.swing.JTable jTable_Itens;
    private javax.swing.JTextField jTextField_Quantidade;
    // End of variables declaration//GEN-END:variables
}
