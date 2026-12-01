/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import controller.*;
import dto.ProdutoDTO;
import exception.DadoInvalidoException;
import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import util.Sessao;

/**
 *
 * @author Igor de Carles
 */
public class TelaProdutos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(TelaProdutos.class.getName());
    private ProdutoController controller = new ProdutoController();

    /**
     * Creates new form TelaProdutos
     */
    public TelaProdutos() {
        initComponents();
        atualizarTabela();
    }

    public void voltar() {
        TelaPrincipal telaPrincipal = new TelaPrincipal();
        telaPrincipal.setVisible(true);
        this.dispose();
    }

    public ProdutoController getController() {
        return this.controller;
    }

    public void setController(ProdutoController controller) {
        this.controller = controller;
    }

    public void salvarProduto() {
        if (!validarCampos()) {
            return;
        }
        try {
            ProdutoDTO dto = montarDTO();
            if (!confirmarPrejuizo(dto)) {
                return;
            }
            controller.cadastrar(dto);
            mostrarMensagem("Produto cadastrado com sucesso.");
            limparCampos();
            atualizarTabela();
        } catch (NumberFormatException e) {
            mostrarMensagem(e.getMessage());
        } catch (DadoInvalidoException e) {
            mostrarMensagem(e.getMessage());
        } catch (IOException e) {
            mostrarMensagem("Não foi possível gravar o arquivo de produtos.");
        }
    }

    public void editarProduto() {
        if (jTextField_Codigo.getText().trim().isEmpty()) {
            mostrarMensagem("Busque um produto antes de editar.");
            return;
        }
        if (!validarCampos()) {
            return;
        }
        try {
            ProdutoDTO dto = montarDTO();
            if (!confirmarPrejuizo(dto)) {
                return;
            }
            controller.editar(dto);
            mostrarMensagem("Produto alterado com sucesso.");
            limparCampos();
            atualizarTabela();
        } catch (NumberFormatException e) {
            mostrarMensagem(e.getMessage());
        } catch (DadoInvalidoException e) {
            mostrarMensagem(e.getMessage());
        } catch (IOException e) {
            mostrarMensagem("Não foi possível gravar o arquivo de produtos.");
        }
    }

    public void excluirProduto() {
        String codigo = jTextField_Codigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarMensagem("Busque um produto antes de excluir.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Excluir o produto " + codigo + " - " + jTextField_Nome.getText() + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.excluir(codigo);
            if (controller.buscar(codigo) != null) {
                mostrarMensagem("O produto tem movimentações e foi inativado.");
            } else {
                mostrarMensagem("Produto excluído.");
            }
            limparCampos();
            atualizarTabela();
        } catch (DadoInvalidoException e) {
            mostrarMensagem(e.getMessage());
        } catch (IOException e) {
            mostrarMensagem("Não foi possível gravar o arquivo de produtos.");
        }
    }

   public void registrarEntrada() {
    // registra a entrada de estoque (compra) do produto selecionado (RF07)
    // no final, chamar atualizarTabela() para mostrar o saldo novo (RF09)
}

    public void consultarEstoque() {
        atualizarTabela();
    }

    public void buscarProduto() {
        String texto = jTextField_Busca.getText().trim();
        if (texto.isEmpty()) {
            atualizarTabela();
            return;
        }
        try {
            ProdutoDTO dto = controller.buscar(texto);
            if (dto == null) {
                mostrarMensagem("Produto não encontrado.");
                return;
            }
            jTextField_Codigo.setText(dto.getCodigo());
            jTextField_Nome.setText(dto.getNome());
            jTextField_Descricao.setText(dto.getDescricao());
            jTextField_Categoria.setText(dto.getCategoria());
            jComboBox_UnidadeMedida.setSelectedItem(dto.getUnidadeMedida());
            jTextField_PrecoCusto.setText(formatar(dto.getPrecoCusto()));
            jTextField_Preco.setText(formatar(dto.getPreco()));
            jTextField_PrecoAtacado.setText(dto.getPrecoAtacado() > 0 ? formatar(dto.getPrecoAtacado()) : "");
            jTextField_QtdMinAtacado.setText(dto.getQtdMinAtacado() > 0 ? String.valueOf(dto.getQtdMinAtacado()) : "");
            jTextField_EstoqueMinimo.setText(String.valueOf(dto.getEstoqueMinimo()));
            jTextField_Codigo.setEditable(false);
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de produtos.");
        }
    }

    public void destacarAbaixoDoMinimo() {
        // mostra só os produtos sem estoque ou abaixo do mínimo (RF13)
    }

    public void atualizarTabela() {
        DefaultTableModel modelo = (DefaultTableModel) jTable_Produtos.getModel();
        modelo.setRowCount(0);
        try {
            List<ProdutoDTO> produtos = controller.listar();
            int aRepor = 0;
            for (ProdutoDTO p : produtos) {
                if (!p.isAtivo() && !jCheckBox_Inativos.isSelected()) {
                    continue;
                }
                modelo.addRow(new Object[] {
                        p.getCodigo(),
                        p.getNome(),
                        p.getCategoria(),
                        p.getUnidadeMedida(),
                        formatar(p.getPreco()),
                        p.getQuantidade(),
                        p.getEstoqueMinimo(),
                        p.isAtivo() ? p.getSituacaoEstoque() : "Inativo"
                });
                if (p.isAtivo() && p.getQuantidade() <= p.getEstoqueMinimo()) {
                    aRepor++;
                }
            }
            if (produtos.isEmpty()) {
                jLabel_Resumo.setText("Nenhum produto cadastrado");
            } else {
                jLabel_Resumo.setText(modelo.getRowCount() + " produtos · " + aRepor + " a repor");
            }
        } catch (IOException e) {
            mostrarMensagem("Não foi possível ler o arquivo de produtos.");
        }
    }

    public boolean validarCampos() {
        if (jTextField_Codigo.getText().trim().isEmpty()
                || jTextField_Nome.getText().trim().isEmpty()
                || jTextField_Categoria.getText().trim().isEmpty()
                || jTextField_PrecoCusto.getText().trim().isEmpty()
                || jTextField_Preco.getText().trim().isEmpty()
                || jTextField_EstoqueMinimo.getText().trim().isEmpty()) {
            mostrarMensagem("Preencha código, nome, categoria, preço de custo, preço de venda e estoque mínimo.");
            return false;
        }
        return true;
    }

    public void limparCampos() {
        jTextField_Codigo.setText("");
        jTextField_Codigo.setEditable(true);
        jTextField_Nome.setText("");
        jTextField_Descricao.setText("");
        jTextField_Categoria.setText("");
        jComboBox_UnidadeMedida.setSelectedIndex(0);
        jTextField_PrecoCusto.setText("");
        jTextField_Preco.setText("");
        jTextField_PrecoAtacado.setText("");
        jTextField_QtdMinAtacado.setText("");
        jTextField_EstoqueMinimo.setText("");
        jTextField_QtdEntrada.setText("");
        jTextField_PrecoEntrada.setText("");
        jTextField_Busca.setText("");
        jTextField_Codigo.requestFocus();
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    private boolean confirmarPrejuizo(ProdutoDTO dto) {
        if (dto.getPreco() >= dto.getPrecoCusto()) {
            return true;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "O preço de venda é menor que o preço de custo. Deseja salvar mesmo assim?",
                "Confirmar preço", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    private double lerNumero(JTextField campo, String nomeCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(texto.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new NumberFormatException(nomeCampo + " precisa ser um número (ex.: 24,90).");
        }
    }

    private String formatar(double valor) {
        return String.format("%.2f", valor).replace(".", ",");
    }

    private ProdutoDTO montarDTO() {
        ProdutoDTO dto = new ProdutoDTO();
        dto.setCodigo(jTextField_Codigo.getText().trim());
        dto.setNome(jTextField_Nome.getText().trim());
        dto.setDescricao(jTextField_Descricao.getText().trim());
        dto.setCategoria(jTextField_Categoria.getText().trim());
        dto.setCnpjEmpresa(Sessao.getCnpjEmpresa());
        dto.setUnidadeMedida((String) jComboBox_UnidadeMedida.getSelectedItem());
        dto.setPrecoCusto(lerNumero(jTextField_PrecoCusto, "Preço de custo"));
        dto.setPreco(lerNumero(jTextField_Preco, "Preço de venda"));
        dto.setPrecoAtacado(lerNumero(jTextField_PrecoAtacado, "Preço de atacado"));
        dto.setQtdMinAtacado(lerNumero(jTextField_QtdMinAtacado, "Quantidade mínima de atacado"));
        dto.setEstoqueMinimo(lerNumero(jTextField_EstoqueMinimo, "Estoque mínimo"));
        return dto;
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
        jLabel_Empresa = new javax.swing.JLabel();
        jLabel_SecaoCadastro = new javax.swing.JLabel();
        jLabel_Codigo = new javax.swing.JLabel();
        jTextField_Codigo = new javax.swing.JTextField();
        jLabel_Nome = new javax.swing.JLabel();
        jTextField_Nome = new javax.swing.JTextField();
        jLabel_Categoria = new javax.swing.JLabel();
        jTextField_Categoria = new javax.swing.JTextField();
        jLabel_Descricao = new javax.swing.JLabel();
        jTextField_Descricao = new javax.swing.JTextField();
        jLabel_UnidadeMedida = new javax.swing.JLabel();
        jComboBox_UnidadeMedida = new javax.swing.JComboBox<>();
        jLabel_PrecoCusto = new javax.swing.JLabel();
        jTextField_PrecoCusto = new javax.swing.JTextField();
        jLabel_Preco = new javax.swing.JLabel();
        jTextField_Preco = new javax.swing.JTextField();
        jLabel_EstoqueMinimo = new javax.swing.JLabel();
        jTextField_EstoqueMinimo = new javax.swing.JTextField();
        jLabel_PrecoAtacado = new javax.swing.JLabel();
        jTextField_PrecoAtacado = new javax.swing.JTextField();
        jLabel_QtdMinAtacado = new javax.swing.JLabel();
        jTextField_QtdMinAtacado = new javax.swing.JTextField();
        jLabel_AtacadoInfo = new javax.swing.JLabel();
        jButton_Salvar = new javax.swing.JButton();
        jButton_Editar = new javax.swing.JButton();
        jButton_Excluir = new javax.swing.JButton();
        jButton_Limpar = new javax.swing.JButton();
        jLabel_SecaoEntrada = new javax.swing.JLabel();
        jLabel_QtdEntrada = new javax.swing.JLabel();
        jTextField_QtdEntrada = new javax.swing.JTextField();
        jLabel_PrecoEntrada = new javax.swing.JLabel();
        jTextField_PrecoEntrada = new javax.swing.JTextField();
        jButton_Entrada = new javax.swing.JButton();
        jLabel_Busca = new javax.swing.JLabel();
        jTextField_Busca = new javax.swing.JTextField();
        jButton_Buscar = new javax.swing.JButton();
        jCheckBox_Inativos = new javax.swing.JCheckBox();
        jCheckBox_Repor = new javax.swing.JCheckBox();
        jScrollPane_Produtos = new javax.swing.JScrollPane();
        jTable_Produtos = new javax.swing.JTable();
        jLabel_Resumo = new javax.swing.JLabel();
        jButton_Voltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel_Titulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel_Titulo.setText("Produtos e Estoque");

        jLabel_Empresa.setForeground(new java.awt.Color(90, 90, 90));
        jLabel_Empresa.setText("Empresa");

        jLabel_SecaoCadastro.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_SecaoCadastro.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_SecaoCadastro.setText("Cadastro do produto");

        jLabel_Codigo.setText("Código:");

        jLabel_Nome.setText("Nome:");

        jLabel_Categoria.setText("Categoria:");

        jLabel_Descricao.setText("Descrição:");

        jLabel_UnidadeMedida.setText("Unidade:");

        jComboBox_UnidadeMedida.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "UN", "KG", "L", "M" }));

        jLabel_PrecoCusto.setText("Preço de custo:");

        jLabel_Preco.setText("Preço de venda:");

        jLabel_EstoqueMinimo.setText("Estoque mínimo:");

        jLabel_PrecoAtacado.setText("Preço atacado:");

        jLabel_QtdMinAtacado.setText("Qtd. mín. atacado:");

        jLabel_AtacadoInfo.setForeground(new java.awt.Color(90, 90, 90));
        jLabel_AtacadoInfo.setText("(opcional: preencha os dois ou nenhum)");

        jButton_Salvar.setText("Salvar");
        jButton_Salvar.addActionListener(this::jButton_SalvarActionPerformed);

        jButton_Editar.setText("Editar");
        jButton_Editar.addActionListener(this::jButton_EditarActionPerformed);

        jButton_Excluir.setText("Excluir");
        jButton_Excluir.addActionListener(this::jButton_ExcluirActionPerformed);

        jButton_Limpar.setText("Limpar");
        jButton_Limpar.addActionListener(this::jButton_LimparActionPerformed);

        jLabel_SecaoEntrada.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel_SecaoEntrada.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_SecaoEntrada.setText("Entrada de estoque (compra)");

        jLabel_QtdEntrada.setText("Quantidade:");

        jLabel_PrecoEntrada.setText("Preço unitário:");

        jButton_Entrada.setText("Registrar entrada");
        jButton_Entrada.addActionListener(this::jButton_EntradaActionPerformed);

        jLabel_Busca.setText("Buscar:");

        jButton_Buscar.setText("Buscar");
        jButton_Buscar.addActionListener(this::jButton_BuscarActionPerformed);

        jCheckBox_Inativos.setText("Mostrar inativos");
        jCheckBox_Inativos.addActionListener(this::jCheckBox_InativosActionPerformed);

        jCheckBox_Repor.setText("Só produtos a repor");
        jCheckBox_Repor.addActionListener(this::jCheckBox_ReporActionPerformed);

        jTable_Produtos.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {

                },
                new String[] {
                        "Código", "Produto", "Categoria", "Un.", "Preço (R$)", "Estoque", "Mínimo", "Situação"
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jTable_Produtos.getTableHeader().setReorderingAllowed(false);
        jScrollPane_Produtos.setViewportView(jTable_Produtos);

        jLabel_Resumo.setForeground(new java.awt.Color(31, 78, 121));
        jLabel_Resumo.setText("0 produtos · 0 a repor");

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
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(jLabel_Titulo)
                                                        .addComponent(jLabel_Empresa)
                                                        .addComponent(jLabel_SecaoCadastro)
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_Codigo,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Codigo,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 120,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_Nome,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 60,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Nome,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 280,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_Categoria,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 75,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Categoria,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 160,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_Descricao,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Descricao,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 466,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_UnidadeMedida,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 75,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jComboBox_UnidadeMedida,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_PrecoCusto,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_PrecoCusto,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_Preco,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Preco,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_EstoqueMinimo,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_EstoqueMinimo,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_PrecoAtacado,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_PrecoAtacado,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_QtdMinAtacado,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_QtdMinAtacado,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_AtacadoInfo))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jButton_Salvar,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jButton_Editar,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jButton_Excluir,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jButton_Limpar,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addComponent(jLabel_SecaoEntrada)
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_QtdEntrada,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_QtdEntrada,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jLabel_PrecoEntrada,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_PrecoEntrada,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jButton_Entrada,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 160,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jLabel_Busca,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 110,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jTextField_Busca,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 260,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jButton_Buscar,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE, 100,
                                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jCheckBox_Inativos)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                                .addComponent(jCheckBox_Repor))
                                                        .addComponent(jScrollPane_Produtos,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, 880,
                                                                Short.MAX_VALUE))
                                                .addGap(0, 0, Short.MAX_VALUE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel_Resumo)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(jButton_Voltar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addContainerGap()));
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel_Titulo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel_Empresa)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel_SecaoCadastro)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Codigo)
                                        .addComponent(jTextField_Codigo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_Nome)
                                        .addComponent(jTextField_Nome, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_Categoria)
                                        .addComponent(jTextField_Categoria, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Descricao)
                                        .addComponent(jTextField_Descricao, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_UnidadeMedida)
                                        .addComponent(jComboBox_UnidadeMedida, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_PrecoCusto)
                                        .addComponent(jTextField_PrecoCusto, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_Preco)
                                        .addComponent(jTextField_Preco, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_EstoqueMinimo)
                                        .addComponent(jTextField_EstoqueMinimo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_PrecoAtacado)
                                        .addComponent(jTextField_PrecoAtacado, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_QtdMinAtacado)
                                        .addComponent(jTextField_QtdMinAtacado, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_AtacadoInfo))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jButton_Salvar)
                                        .addComponent(jButton_Editar)
                                        .addComponent(jButton_Excluir)
                                        .addComponent(jButton_Limpar))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel_SecaoEntrada)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_QtdEntrada)
                                        .addComponent(jTextField_QtdEntrada, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel_PrecoEntrada)
                                        .addComponent(jTextField_PrecoEntrada, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_Entrada))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Busca)
                                        .addComponent(jTextField_Busca, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jButton_Buscar)
                                        .addComponent(jCheckBox_Inativos)
                                        .addComponent(jCheckBox_Repor))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jScrollPane_Produtos, javax.swing.GroupLayout.DEFAULT_SIZE, 193,
                                        Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel_Resumo)
                                        .addComponent(jButton_Voltar))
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

    private void jButton_SalvarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_SalvarActionPerformed
        salvarProduto();
    }// GEN-LAST:event_jButton_SalvarActionPerformed

    private void jButton_EditarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_EditarActionPerformed
        editarProduto();
    }// GEN-LAST:event_jButton_EditarActionPerformed

    private void jButton_ExcluirActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_ExcluirActionPerformed
        excluirProduto();
    }// GEN-LAST:event_jButton_ExcluirActionPerformed

    private void jButton_LimparActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_LimparActionPerformed
        limparCampos();
    }// GEN-LAST:event_jButton_LimparActionPerformed

    private void jButton_EntradaActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_EntradaActionPerformed
        registrarEntrada();
    }// GEN-LAST:event_jButton_EntradaActionPerformed

    private void jButton_BuscarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_BuscarActionPerformed
        buscarProduto();
    }// GEN-LAST:event_jButton_BuscarActionPerformed

    private void jCheckBox_InativosActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jCheckBox_InativosActionPerformed
        consultarEstoque();
    }// GEN-LAST:event_jCheckBox_InativosActionPerformed

    private void jCheckBox_ReporActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jCheckBox_ReporActionPerformed
        destacarAbaixoDoMinimo();
    }// GEN-LAST:event_jCheckBox_ReporActionPerformed

    private void jButton_VoltarActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton_VoltarActionPerformed
        voltar();
    }// GEN-LAST:event_jButton_VoltarActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new TelaProdutos().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton_Buscar;
    private javax.swing.JButton jButton_Editar;
    private javax.swing.JButton jButton_Entrada;
    private javax.swing.JButton jButton_Excluir;
    private javax.swing.JButton jButton_Limpar;
    private javax.swing.JButton jButton_Salvar;
    private javax.swing.JButton jButton_Voltar;
    private javax.swing.JCheckBox jCheckBox_Inativos;
    private javax.swing.JCheckBox jCheckBox_Repor;
    private javax.swing.JComboBox<String> jComboBox_UnidadeMedida;
    private javax.swing.JLabel jLabel_AtacadoInfo;
    private javax.swing.JLabel jLabel_Busca;
    private javax.swing.JLabel jLabel_Categoria;
    private javax.swing.JLabel jLabel_Codigo;
    private javax.swing.JLabel jLabel_Descricao;
    private javax.swing.JLabel jLabel_Empresa;
    private javax.swing.JLabel jLabel_EstoqueMinimo;
    private javax.swing.JLabel jLabel_Nome;
    private javax.swing.JLabel jLabel_Preco;
    private javax.swing.JLabel jLabel_PrecoAtacado;
    private javax.swing.JLabel jLabel_PrecoCusto;
    private javax.swing.JLabel jLabel_PrecoEntrada;
    private javax.swing.JLabel jLabel_QtdEntrada;
    private javax.swing.JLabel jLabel_QtdMinAtacado;
    private javax.swing.JLabel jLabel_Resumo;
    private javax.swing.JLabel jLabel_SecaoCadastro;
    private javax.swing.JLabel jLabel_SecaoEntrada;
    private javax.swing.JLabel jLabel_Titulo;
    private javax.swing.JLabel jLabel_UnidadeMedida;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane_Produtos;
    private javax.swing.JTable jTable_Produtos;
    private javax.swing.JTextField jTextField_Busca;
    private javax.swing.JTextField jTextField_Categoria;
    private javax.swing.JTextField jTextField_Codigo;
    private javax.swing.JTextField jTextField_Descricao;
    private javax.swing.JTextField jTextField_EstoqueMinimo;
    private javax.swing.JTextField jTextField_Nome;
    private javax.swing.JTextField jTextField_Preco;
    private javax.swing.JTextField jTextField_PrecoAtacado;
    private javax.swing.JTextField jTextField_PrecoCusto;
    private javax.swing.JTextField jTextField_PrecoEntrada;
    private javax.swing.JTextField jTextField_QtdEntrada;
    private javax.swing.JTextField jTextField_QtdMinAtacado;
    // End of variables declaration//GEN-END:variables
}
