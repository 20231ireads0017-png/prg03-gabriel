/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.paciente.view;

import br.com.ifba.paciente.controller.PacienteIController;
import br.com.ifba.paciente.entity.Paciente;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author gabri
 */
@Component
public class TelaCRUDPaciente extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCRUDPaciente.class.getName());

    /**
     * Creates new form TelaCRUDPaciente
     */
    @Autowired
    private PacienteIController controller;

    private String cartaoSusSelecionado;

    public TelaCRUDPaciente() {
        initComponents();
        configurarTabela();
        configurarEventos();
    }

    public java.awt.Container obterPainel() {
        return getContentPane();
    }

    private void configurarTabela() {
        tblPacientes.setModel(new DefaultTableModel(
                new Object[]{"ID", "Nome", "Cartão SUS"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblPacientes.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnCadastrar.addActionListener(e -> cadastrar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());

        tblPacientes.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        selecionarRegistro();
                    }
                });
    }

    public void carregarTabela() {
        DefaultTableModel modelo
                = (DefaultTableModel) tblPacientes.getModel();

        modelo.setRowCount(0);

        for (Paciente paciente : controller.findAll()) {
            modelo.addRow(new Object[]{
                paciente.getId(),
                paciente.getNome(),
                paciente.getCartaoSus()
            });
        }
    }

    private void validarCampos() {
        if (txtNome.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o nome do paciente.");
        }

        if (txtCartaoSus.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o número do Cartão SUS.");
        }
    }

    private void cadastrar() {
        try {
            validarCampos();

            Paciente paciente = new Paciente(
                    txtNome.getText().trim(),
                    txtCartaoSus.getText().trim());

            controller.save(paciente);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Paciente cadastrado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (cartaoSusSelecionado == null) {
            JOptionPane.showMessageDialog(txtNome,
                    "Selecione um paciente na tabela.");
            return;
        }

        try {
            validarCampos();

            Paciente paciente = controller.findByCartaoSus(
                    cartaoSusSelecionado);

            if (paciente == null) {
                throw new IllegalArgumentException(
                        "Paciente não encontrado.");
            }

            paciente.setNome(txtNome.getText().trim());

            paciente.setCartaoSus(
                    txtCartaoSus.getText().trim());

            controller.update(paciente);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Paciente atualizado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (cartaoSusSelecionado == null) {
            JOptionPane.showMessageDialog(txtNome,
                    "Selecione um paciente na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                txtNome,
                "Deseja excluir este paciente?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Paciente paciente = controller.findByCartaoSus(
                    cartaoSusSelecionado);

            if (paciente == null) {
                throw new IllegalArgumentException(
                        "Paciente não encontrado.");
            }

            controller.delete(paciente);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Paciente excluído com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarRegistro() {
        int linha = tblPacientes.getSelectedRow();

        if (linha < 0) {
            cartaoSusSelecionado = null;
            return;
        }

        cartaoSusSelecionado = (String) tblPacientes.getValueAt(linha, 2);

        txtNome.setText(
                (String) tblPacientes.getValueAt(linha, 1));

        txtCartaoSus.setText(cartaoSusSelecionado);
    }

    private void limparCampos() {
        tblPacientes.clearSelection();

        cartaoSusSelecionado = null;

        txtNome.setText("");
        txtCartaoSus.setText("");

        txtNome.requestFocusInWindow();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblNome = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        lblCartaoSus = new javax.swing.JLabel();
        txtCartaoSus = new javax.swing.JTextField();
        btnCadastrar = new javax.swing.JButton();
        btnAtualizar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPacientes = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setText("Pacientes");

        lblNome.setText("Nome:");

        lblCartaoSus.setText("Cartão SUS:");

        btnCadastrar.setText("Cadastrar");

        btnAtualizar.setText("Atualizar");

        btnExcluir.setText("Excluir");

        tblPacientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nome", "Cartão SUS"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Long.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPacientes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCartaoSus)
                        .addGap(18, 18, 18)
                        .addComponent(txtCartaoSus))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblNome)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtNome))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(btnCadastrar)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnAtualizar)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnExcluir))
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 493, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(0, 0, Short.MAX_VALUE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNome))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCartaoSus)
                    .addComponent(txtCartaoSus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar)
                    .addComponent(btnAtualizar)
                    .addComponent(btnExcluir))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
        java.awt.EventQueue.invokeLater(() -> new TelaCRUDPaciente().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCartaoSus;
    private javax.swing.JLabel lblNome;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblPacientes;
    private javax.swing.JTextField txtCartaoSus;
    private javax.swing.JTextField txtNome;
    // End of variables declaration//GEN-END:variables
}
