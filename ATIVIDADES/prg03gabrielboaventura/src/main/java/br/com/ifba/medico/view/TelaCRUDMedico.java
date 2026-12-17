/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.medico.view;

import br.com.ifba.medico.controller.MedicoIController;
import br.com.ifba.medico.entity.Medico;
import br.com.ifba.especialidade.controller.EspecialidadeIController;
import br.com.ifba.especialidade.entity.Especialidade;
import br.com.ifba.unidadesaude.controller.UnidadeSaudeIController;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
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
public class TelaCRUDMedico extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCRUDMedico.class.getName());

    /**
     * Creates new form TelaCRUDMedico
     */
    @Autowired
    private MedicoIController controller;

    @Autowired
    private EspecialidadeIController especialidadeController;

    @Autowired
    private UnidadeSaudeIController unidadeSaudeController;

    private Long idSelecionado;

    private List<Especialidade> especialidades = new ArrayList<>();

    private List<UnidadeSaude> unidadesSaude = new ArrayList<>();

    public TelaCRUDMedico() {
        initComponents();
        configurarTabela();
        configurarEventos();
    }

    public java.awt.Container obterPainel() {
        return getContentPane();
    }

    private void configurarTabela() {
        tblMedicos.setModel(new DefaultTableModel(
                new Object[]{"ID", "Nome", "Especialidade",
                    "Unidade de Saúde", "Limite diário"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblMedicos.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnCadastrar.addActionListener(e -> cadastrar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());

        tblMedicos.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        selecionarRegistro();
                    }
                });
    }

    public void carregarCombos() {
        especialidades = especialidadeController.findAll();
        unidadesSaude = unidadeSaudeController.findAll();

        cmbEspecialidade.removeAllItems();
        cmbUnidadeSaude.removeAllItems();

        for (Especialidade especialidade : especialidades) {
            cmbEspecialidade.addItem(especialidade.getNome());
        }

        for (UnidadeSaude unidade : unidadesSaude) {
            cmbUnidadeSaude.addItem(unidade.getNome());
        }

        cmbEspecialidade.setSelectedIndex(-1);
        cmbUnidadeSaude.setSelectedIndex(-1);
    }

    public void carregarTabela() {
        DefaultTableModel modelo
                = (DefaultTableModel) tblMedicos.getModel();

        modelo.setRowCount(0);

        for (Medico medico : controller.findAll()) {
            modelo.addRow(new Object[]{
                medico.getId(),
                medico.getNome(),
                medico.getEspecialidade().getNome(),
                medico.getUnidadeSaude().getNome(),
                medico.getLimiteAtendimentosDiarios()
            });
        }
    }

    private void preencherMedico(Medico medico) {
        if (txtNome.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o nome do médico.");
        }

        int indiceEspecialidade = cmbEspecialidade.getSelectedIndex();
        int indiceUnidade = cmbUnidadeSaude.getSelectedIndex();

        if (indiceEspecialidade < 0) {
            throw new IllegalArgumentException(
                    "Selecione uma especialidade.");
        }

        if (indiceUnidade < 0) {
            throw new IllegalArgumentException(
                    "Selecione uma unidade de saúde.");
        }

        int limite;

        try {
            limite = Integer.parseInt(
                    txtLimiteAtendimentos.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Informe um número inteiro para o limite diário.");
        }

        if (limite <= 0) {
            throw new IllegalArgumentException(
                    "O limite diário deve ser maior que zero.");
        }

        medico.setNome(txtNome.getText().trim());

        medico.setEspecialidade(
                especialidades.get(indiceEspecialidade));

        medico.setUnidadeSaude(
                unidadesSaude.get(indiceUnidade));

        medico.setLimiteAtendimentosDiarios(limite);
    }

    private void cadastrar() {
        try {
            Medico medico = new Medico();

            preencherMedico(medico);

            String crm = JOptionPane.showInputDialog(
                    txtNome,
                    "Informe o CRM do médico (exemplo: 12345-BA):");

            if (crm == null) {
                return;
            }

            if (crm.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "O CRM é obrigatório.");
            }

            medico.setCrm(crm.trim().toUpperCase());

            controller.save(medico);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Médico cadastrado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtNome,
                    "Selecione um médico na tabela.");
            return;
        }

        try {
            Medico medico = controller.findById(idSelecionado);

            preencherMedico(medico);

            controller.update(medico);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Médico atualizado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtNome,
                    "Selecione um médico na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                txtNome,
                "Deseja excluir este médico?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Medico medico = controller.findById(idSelecionado);

            controller.delete(medico);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtNome,
                    "Médico excluído com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarRegistro() {
        int linha = tblMedicos.getSelectedRow();

        if (linha < 0) {
            idSelecionado = null;
            return;
        }

        try {
            idSelecionado = (Long) tblMedicos.getValueAt(linha, 0);

            Medico medico = controller.findById(idSelecionado);

            txtNome.setText(medico.getNome());
            txtLimiteAtendimentos.setText(
                    String.valueOf(medico.getLimiteAtendimentosDiarios()));

            cmbEspecialidade.setSelectedIndex(-1);
            cmbUnidadeSaude.setSelectedIndex(-1);

            for (int i = 0; i < especialidades.size(); i++) {
                if (especialidades.get(i).getId().equals(
                        medico.getEspecialidade().getId())) {

                    cmbEspecialidade.setSelectedIndex(i);
                    break;
                }
            }

            for (int i = 0; i < unidadesSaude.size(); i++) {
                if (unidadesSaude.get(i).getId().equals(
                        medico.getUnidadeSaude().getId())) {

                    cmbUnidadeSaude.setSelectedIndex(i);
                    break;
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtNome,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tblMedicos.clearSelection();

        idSelecionado = null;

        txtNome.setText("");
        txtLimiteAtendimentos.setText("20");

        cmbEspecialidade.setSelectedIndex(-1);
        cmbUnidadeSaude.setSelectedIndex(-1);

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

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        lblTitulo = new javax.swing.JLabel();
        lblNome = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        lblEspecialidade = new javax.swing.JLabel();
        cmbEspecialidade = new javax.swing.JComboBox<>();
        lblUnidadeSaude = new javax.swing.JLabel();
        cmbUnidadeSaude = new javax.swing.JComboBox<>();
        btnCadastrar = new javax.swing.JButton();
        btnAtualizar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMedicos = new javax.swing.JTable();
        lblLimiteAtendimentos = new javax.swing.JLabel();
        txtLimiteAtendimentos = new javax.swing.JTextField();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setText("Médicos");

        lblNome.setText("Nome:");

        txtNome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNomeActionPerformed(evt);
            }
        });

        lblEspecialidade.setText("Especialidade:");

        cmbEspecialidade.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblUnidadeSaude.setText("Unidade de saúde:");

        cmbUnidadeSaude.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnCadastrar.setText("Cadastrar");
        btnCadastrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCadastrarActionPerformed(evt);
            }
        });

        btnAtualizar.setText("Atualizar");

        btnExcluir.setText("Excluir");

        tblMedicos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nome", "Especialidade", "Unidade de Saúde"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Long.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblMedicos);

        lblLimiteAtendimentos.setText("Limite diário de atendimentos:");

        txtLimiteAtendimentos.setText("20");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblEspecialidade)
                                .addGap(18, 18, 18)
                                .addComponent(cmbEspecialidade, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblUnidadeSaude)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbUnidadeSaude, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblNome)
                                .addGap(18, 18, 18)
                                .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 416, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(21, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblLimiteAtendimentos)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtLimiteAtendimentos, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnCadastrar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnAtualizar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnExcluir)))
                        .addGap(0, 242, Short.MAX_VALUE))))
            .addComponent(jScrollPane2)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(lblNome))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEspecialidade)
                    .addComponent(cmbEspecialidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUnidadeSaude)
                    .addComponent(cmbUnidadeSaude, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLimiteAtendimentos)
                    .addComponent(txtLimiteAtendimentos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar)
                    .addComponent(btnAtualizar)
                    .addComponent(btnExcluir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCadastrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCadastrarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCadastrarActionPerformed

    private void txtNomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNomeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNomeActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new TelaCRUDMedico().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JComboBox<String> cmbEspecialidade;
    private javax.swing.JComboBox<String> cmbUnidadeSaude;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblEspecialidade;
    private javax.swing.JLabel lblLimiteAtendimentos;
    private javax.swing.JLabel lblNome;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUnidadeSaude;
    private javax.swing.JTable tblMedicos;
    private javax.swing.JTextField txtLimiteAtendimentos;
    private javax.swing.JTextField txtNome;
    // End of variables declaration//GEN-END:variables
}
