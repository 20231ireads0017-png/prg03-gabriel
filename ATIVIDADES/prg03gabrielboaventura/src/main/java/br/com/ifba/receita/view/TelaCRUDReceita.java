/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.receita.view;

import br.com.ifba.receita.controller.ReceitaIController;
import br.com.ifba.receita.entity.Receita;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.repository.ConsultaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author gabri
 */
@Component
public class TelaCRUDReceita extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCRUDReceita.class.getName());

    /**
     * Creates new form TelaCRUDReceita
     */
    @Autowired
    private ReceitaIController controller;

    @Autowired
    private ConsultaRepository consultaRepository;

    private Long idSelecionado;

    private List<Consulta> consultas = new ArrayList<>();

    public TelaCRUDReceita() {
        initComponents();
        configurarTabela();
        configurarEventos();
    }

    public java.awt.Container obterPainel() {
        return getContentPane();
    }

    private void configurarTabela() {
        tblReceitas.setModel(new DefaultTableModel(
                new Object[]{"ID", "Medicamento", "Dosagem", "Consulta"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblReceitas.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnCadastrar.addActionListener(e -> cadastrar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());

        tblReceitas.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        selecionarRegistro();
                    }
                });
    }

    private String descreverConsulta(Consulta consulta) {
        return "Consulta " + consulta.getId()
                + " - " + consulta.getEspecialidade()
                + " - " + consulta.getData();
    }

    public void carregarCombos() {
        consultas = consultaRepository.findAll();

        cmbConsulta.removeAllItems();

        for (Consulta consulta : consultas) {
            cmbConsulta.addItem(descreverConsulta(consulta));
        }

        cmbConsulta.setSelectedIndex(-1);
    }

    public void carregarTabela() {
        DefaultTableModel modelo
                = (DefaultTableModel) tblReceitas.getModel();

        modelo.setRowCount(0);

        for (Receita receita : controller.findAll()) {
            modelo.addRow(new Object[]{
                receita.getId(),
                receita.getMedicamento(),
                receita.getDosagem(),
                descreverConsulta(receita.getConsulta())
            });
        }
    }

    private void preencherReceita(Receita receita) {
        if (txtMedicamento.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o medicamento.");
        }

        if (txtDosagem.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a dosagem.");
        }

        int indiceConsulta = cmbConsulta.getSelectedIndex();

        if (indiceConsulta < 0) {
            throw new IllegalArgumentException(
                    "Selecione uma consulta.");
        }

        receita.setMedicamento(
                txtMedicamento.getText().trim());

        receita.setDosagem(
                txtDosagem.getText().trim());

        receita.setConsulta(
                consultas.get(indiceConsulta));
    }

    private void cadastrar() {
        try {
            Receita receita = new Receita();

            preencherReceita(receita);

            String instrucoes = JOptionPane.showInputDialog(
                    txtMedicamento,
                    "Informe as instruções de uso:");

            if (instrucoes == null) {
                return;
            }

            if (instrucoes.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "As instruções são obrigatórias.");
            }

            receita.setInstrucoes(instrucoes.trim());
            receita.setDataEmissao(LocalDate.now());

            controller.save(receita);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtMedicamento,
                    "Receita cadastrada com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    "Selecione uma receita na tabela.");
            return;
        }

        try {
            Receita receita = controller.findById(idSelecionado);

            preencherReceita(receita);

            String instrucoes = JOptionPane.showInputDialog(
                    txtMedicamento,
                    "Informe as instruções de uso:",
                    receita.getInstrucoes());

            if (instrucoes == null) {
                return;
            }

            if (instrucoes.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "As instruções são obrigatórias.");
            }

            receita.setInstrucoes(instrucoes.trim());

            controller.update(receita);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtMedicamento,
                    "Receita atualizada com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    "Selecione uma receita na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                txtMedicamento,
                "Deseja excluir esta receita?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Receita receita = controller.findById(idSelecionado);

            controller.delete(receita);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtMedicamento,
                    "Receita excluída com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarRegistro() {
        int linha = tblReceitas.getSelectedRow();

        if (linha < 0) {
            idSelecionado = null;
            return;
        }

        try {
            idSelecionado = (Long) tblReceitas.getValueAt(linha, 0);

            Receita receita = controller.findById(idSelecionado);

            txtMedicamento.setText(receita.getMedicamento());
            txtDosagem.setText(receita.getDosagem());

            cmbConsulta.setSelectedIndex(-1);

            for (int i = 0; i < consultas.size(); i++) {
                if (consultas.get(i).getId().equals(
                        receita.getConsulta().getId())) {

                    cmbConsulta.setSelectedIndex(i);
                    break;
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtMedicamento,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tblReceitas.clearSelection();

        idSelecionado = null;

        txtMedicamento.setText("");
        txtDosagem.setText("");
        cmbConsulta.setSelectedIndex(-1);

        txtMedicamento.requestFocusInWindow();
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
        lblMedicamento = new javax.swing.JLabel();
        txtMedicamento = new javax.swing.JTextField();
        lblDosagem = new javax.swing.JLabel();
        txtDosagem = new javax.swing.JTextField();
        lblConsulta = new javax.swing.JLabel();
        cmbConsulta = new javax.swing.JComboBox<>();
        btnCadastrar = new javax.swing.JButton();
        btnAtualizar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblReceitas = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setText("Receitas");

        lblMedicamento.setText("Medicamento:");

        lblDosagem.setText("Dosagem:");

        lblConsulta.setText("Consulta:");

        cmbConsulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnCadastrar.setText("Cadastrar");

        btnAtualizar.setText("Atualizar");

        btnExcluir.setText("Excluir");

        tblReceitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Medicamento", "Dosagem", "Consulta"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Long.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblReceitas);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblMedicamento)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, 406, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblDosagem)
                                .addGap(18, 18, 18)
                                .addComponent(txtDosagem))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblConsulta)
                                .addGap(18, 18, 18)
                                .addComponent(cmbConsulta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnCadastrar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnAtualizar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnExcluir)))
                        .addGap(0, 81, Short.MAX_VALUE))
                    .addComponent(jScrollPane1))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMedicamento)
                    .addComponent(txtMedicamento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDosagem)
                    .addComponent(txtDosagem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(cmbConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(lblConsulta)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar)
                    .addComponent(btnAtualizar)
                    .addComponent(btnExcluir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        java.awt.EventQueue.invokeLater(() -> new TelaCRUDReceita().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JComboBox<String> cmbConsulta;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblConsulta;
    private javax.swing.JLabel lblDosagem;
    private javax.swing.JLabel lblMedicamento;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblReceitas;
    private javax.swing.JTextField txtDosagem;
    private javax.swing.JTextField txtMedicamento;
    // End of variables declaration//GEN-END:variables
}
