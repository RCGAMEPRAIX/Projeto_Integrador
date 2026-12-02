/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.*;
import dto.EmpresaDTO;
import model.Usuario;

/**
 *
 * @author Igor de Carles
 */
public class TelaEmpresas extends javax.swing.JFrame {
    private ControllerUsuario controllerUsuario = new ControllerUsuario();
    private int idEmpresaSelecionada = -1;
    private boolean empresaAtivaSelecionada;

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(TelaEmpresas.class.getName());
    private ControllerEmpresa controller = new ControllerEmpresa();

    /**
     * Creates new form TelaEmpresas
     */
    public TelaEmpresas() {
        initComponents();
        jTextField_Cnpj.setEditable(false);
        jTextField_Usuario.setEditable(false);
    }

    public ControllerEmpresa getController() {
        return this.controller;
    }

    public void setController(ControllerEmpresa controller) {
        this.controller = controller;
    }

    public void buscarEmpresa() {
        String busca = jTextField_Busca.getText().trim();

        if (busca.isBlank()) {
            mostrarMensagem("Digite um CNPJ ou uma razão social.");
            return;
        }

        try {
            EmpresaDTO encontrada = null;

            for (EmpresaDTO empresa : controller.listar()) {

                boolean mesmoCnpj = empresa.getCnpj().equalsIgnoreCase(busca);

                boolean mesmaRazaoSocial = empresa.getRazaoSocial()
                        .toLowerCase()
                        .contains(busca.toLowerCase());

                if (mesmoCnpj || mesmaRazaoSocial) {
                    encontrada = empresa;
                    break;
                }
            }

            if (encontrada == null) {
                mostrarMensagem("Empresa não encontrada.");
                limparCampos();
                return;
            }

            carregarEmpresa(encontrada);

        } catch (java.io.IOException erro) {
            mostrarMensagem("Erro ao buscar empresa: " + erro.getMessage());
        }

    }

    public void editarEmpresa() {
        if (!validarCampos()) {
            return;
        }

        try {
            controller.editar(
                    jTextField_Cnpj.getText().trim(),
                    montarDTO());

            mostrarMensagem("Empresa atualizada com sucesso!");

        } catch (java.io.IOException | exception.DadoInvalidoException erro) {

            mostrarMensagem("Erro ao editar empresa: " + erro.getMessage());
        }
    }

    public void excluirEmpresa() {
        if (idEmpresaSelecionada == -1) {
            mostrarMensagem("Primeiro, busque uma empresa.");
            return;
        }

        int resposta = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir esta empresa e seu usuário?",
                "Confirmar exclusão",
                javax.swing.JOptionPane.YES_NO_OPTION);

        if (resposta == javax.swing.JOptionPane.YES_OPTION) {

            try {
                controller.excluir(jTextField_Cnpj.getText().trim());

                mostrarMensagem("Empresa e usuário excluídos com sucesso!");

                limparCampos();

            } catch (java.io.IOException erro) {
                mostrarMensagem("Erro ao excluir: " + erro.getMessage());
            }
        }
    }

    public void redefinirSenha() {

        if (idEmpresaSelecionada == -1) {
            mostrarMensagem("Primeiro, busque uma empresa.");
            return;
        }

        String novaSenha = new String(
                jPasswordField_NovaSenha.getPassword());

        try {
            controllerUsuario.redefinirSenha(
                    idEmpresaSelecionada,
                    novaSenha);

            mostrarMensagem("Senha redefinida com sucesso!");

            jPasswordField_NovaSenha.setText("");

        } catch (java.io.IOException | exception.DadoInvalidoException erro) {

            mostrarMensagem("Erro ao redefinir senha: " + erro.getMessage());
        }
    }

    public boolean validarCampos() {
        if (idEmpresaSelecionada == -1) {
            mostrarMensagem("Primeiro, busque uma empresa.");
            return false;
        }

        if (jTextField_RazaoSocial.getText().isBlank() ||
                jTextField_Telefone.getText().isBlank() ||
                jTextField_Email.getText().isBlank()) {

            mostrarMensagem("Preencha todos os campos da empresa.");
            return false;
        }

        return true;
    }

    public void limparCampos() {
        idEmpresaSelecionada = -1;
        empresaAtivaSelecionada = false;

        jTextField_Busca.setText("");
        jTextField_Cnpj.setText("");
        jTextField_RazaoSocial.setText("");
        jTextField_Telefone.setText("");
        jTextField_Email.setText("");
        jTextField_Usuario.setText("");

        jPasswordField_NovaSenha.setText("");

        jLabel_Situacao.setText("—");

    }

    public void mostrarMensagem(String mensagem) {
         javax.swing.JOptionPane.showMessageDialog(
            this,
            mensagem);
    }

    private void carregarEmpresa(EmpresaDTO dto) {

        idEmpresaSelecionada = dto.getId();
        empresaAtivaSelecionada = dto.isAtivo();

        jTextField_Cnpj.setText(dto.getCnpj());
        jTextField_RazaoSocial.setText(dto.getRazaoSocial());
        jTextField_Telefone.setText(dto.getTelefone());
        jTextField_Email.setText(dto.getEmail());

        jLabel_Situacao.setText(
                empresaAtivaSelecionada ? "Ativa" : "Inativa");

        jPasswordField_NovaSenha.setText("");

        try {
            Usuario usuario = controllerUsuario.buscarPorEmpresa(dto.getId());

            if (usuario != null) {
                jTextField_Usuario.setText(usuario.getLogin());
            } else {
                jTextField_Usuario.setText("");
            }

        } catch (java.io.IOException erro) {
            mostrarMensagem("Erro ao carregar usuário: " + erro.getMessage());
        }
    }

    private EmpresaDTO montarDTO() {
        return new EmpresaDTO(
                jTextField_Cnpj.getText().trim(),
                jTextField_RazaoSocial.getText().trim(),
                jTextField_Telefone.getText().trim(),
                jTextField_Email.getText().trim(),
                empresaAtivaSelecionada);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel_Titulo = new javax.swing.JLabel();
        jLabel_Busca = new javax.swing.JLabel();
        jTextField_Busca = new javax.swing.JTextField();
        jButton_Buscar = new javax.swing.JButton();
        jLabel_SecaoEmpresa = new javax.swing.JLabel();
        jLabel_Cnpj = new javax.swing.JLabel();
        jTextField_Cnpj = new javax.swing.JTextField();
        jLabel_RazaoSocial = new javax.swing.JLabel();
        jTextField_RazaoSocial = new javax.swing.JTextField();
        jLabel_Telefone = new javax.swing.JLabel();
        jTextField_Telefone = new javax.swing.JTextField();
        jLabel_Email = new javax.swing.JLabel();
        jTextField_Email = new javax.swing.JTextField();
        jLabel_SituacaoTexto = new javax.swing.JLabel();
        jLabel_Situacao = new javax.swing.JLabel();
        jLabel_SecaoAcesso = new javax.swing.JLabel();
        jLabel_Usuario = new javax.swing.JLabel();
        jTextField_Usuario = new javax.swing.JTextField();
        jLabel_NovaSenha = new javax.swing.JLabel();
        jPasswordField_NovaSenha = new javax.swing.JPasswordField();
        jButton_RedefinirSenha = new javax.swing.JButton();
        jButton_Editar = new javax.swing.JButton();
        jButton_Excluir = new javax.swing.JButton();
        jButton_Limpar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel_Titulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel_Titulo.setText("Buscar, editar ou excluir empresa");

        jLabel_Busca.setText("CNPJ ou razão social:");

        jButton_Buscar.setText("Buscar");
        jButton_Buscar.addActionListener(this::jButton_BuscarActionPerformed);

        jLabel_SecaoEmpresa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_SecaoEmpresa.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_SecaoEmpresa.setText("Dados da empresa");

        jLabel_Cnpj.setText("CNPJ:");

        jLabel_RazaoSocial.setText("Razão social:");

        jLabel_Telefone.setText("Telefone:");

        jLabel_Email.setText("E-mail:");

        jLabel_SituacaoTexto.setText("Situação:");

        jLabel_Situacao.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_Situacao.setText("—");

        jLabel_SecaoAcesso.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_SecaoAcesso.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_SecaoAcesso.setText("Acesso do cliente");

        jLabel_Usuario.setText("Usuário:");

        jLabel_NovaSenha.setText("Nova senha:");

        jButton_RedefinirSenha.setText("Redefinir senha");
        jButton_RedefinirSenha.addActionListener(this::jButton_RedefinirSenhaActionPerformed);

        jButton_Editar.setText("Editar");
        jButton_Editar.addActionListener(this::jButton_EditarActionPerformed);

        jButton_Excluir.setText("Excluir");
        jButton_Excluir.addActionListener(this::jButton_ExcluirActionPerformed);

        jButton_Limpar.setText("Limpar");
        jButton_Limpar.addActionListener(this::jButton_LimparActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel_Titulo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Busca, javax.swing.GroupLayout.PREFERRED_SIZE, 150,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_Busca, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        300, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jButton_Buscar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jLabel_SecaoEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Cnpj, javax.swing.GroupLayout.PREFERRED_SIZE, 130,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_Cnpj, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_RazaoSocial,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 130,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_RazaoSocial,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 360,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Telefone, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_Telefone,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 200,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Email, javax.swing.GroupLayout.PREFERRED_SIZE, 130,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_Email, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        360, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_SituacaoTexto,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 130,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jLabel_Situacao, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(jLabel_SecaoAcesso, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Usuario, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField_Usuario,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 200,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_NovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jPasswordField_NovaSenha,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 200,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jButton_RedefinirSenha,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 150,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jButton_Editar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jButton_Excluir, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jButton_Limpar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel_Titulo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Busca, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_Busca, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_Buscar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel_SecaoEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Cnpj, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_Cnpj, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_RazaoSocial, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_RazaoSocial, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Telefone, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_Telefone, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Email, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_Email, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_SituacaoTexto, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_Situacao, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel_SecaoAcesso, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Usuario, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jTextField_Usuario, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_NovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jPasswordField_NovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_RedefinirSenha, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jButton_Editar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_Excluir, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_Limpar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE,
                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE,
                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton_BuscarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_BuscarActionPerformed
        buscarEmpresa();
    }// GEN-LAST:event_jButton_BuscarActionPerformed

    private void jButton_RedefinirSenhaActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_RedefinirSenhaActionPerformed
        redefinirSenha();
    }// GEN-LAST:event_jButton_RedefinirSenhaActionPerformed

    private void jButton_EditarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_EditarActionPerformed
        editarEmpresa();
    }// GEN-LAST:event_jButton_EditarActionPerformed

    private void jButton_ExcluirActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_ExcluirActionPerformed
        excluirEmpresa();
    }// GEN-LAST:event_jButton_ExcluirActionPerformed

    private void jButton_LimparActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_LimparActionPerformed
        limparCampos();
    }// GEN-LAST:event_jButton_LimparActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        // <editor-fold defaultstate="collapsed" desc=" Look and feel setting code
        // (optional) ">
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
        java.awt.EventQueue.invokeLater(() -> new TelaEmpresas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_Buscar;
    private javax.swing.JButton jButton_Editar;
    private javax.swing.JButton jButton_Excluir;
    private javax.swing.JButton jButton_Limpar;
    private javax.swing.JButton jButton_RedefinirSenha;
    private javax.swing.JLabel jLabel_Busca;
    private javax.swing.JLabel jLabel_Cnpj;
    private javax.swing.JLabel jLabel_Email;
    private javax.swing.JLabel jLabel_NovaSenha;
    private javax.swing.JLabel jLabel_RazaoSocial;
    private javax.swing.JLabel jLabel_SecaoAcesso;
    private javax.swing.JLabel jLabel_SecaoEmpresa;
    private javax.swing.JLabel jLabel_Situacao;
    private javax.swing.JLabel jLabel_SituacaoTexto;
    private javax.swing.JLabel jLabel_Telefone;
    private javax.swing.JLabel jLabel_Titulo;
    private javax.swing.JLabel jLabel_Usuario;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField_NovaSenha;
    private javax.swing.JTextField jTextField_Busca;
    private javax.swing.JTextField jTextField_Cnpj;
    private javax.swing.JTextField jTextField_Email;
    private javax.swing.JTextField jTextField_RazaoSocial;
    private javax.swing.JTextField jTextField_Telefone;
    private javax.swing.JTextField jTextField_Usuario;
    // End of variables declaration//GEN-END:variables
}
