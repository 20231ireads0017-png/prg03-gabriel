/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.exame.view;

import br.com.ifba.exame.controller.ExameIController;
import br.com.ifba.exame.entity.Exame;
import br.com.ifba.paciente.controller.PacienteIController;
import br.com.ifba.paciente.entity.Paciente;
import br.com.ifba.unidadesaude.controller.UnidadeSaudeIController;
import br.com.ifba.unidadesaude.entity.UnidadeSaude;
import br.com.ifba.especialidade.controller.EspecialidadeIController;
import br.com.ifba.especialidade.entity.Especialidade;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author gabri
 */
@Component
public class TelaCRUDExame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCRUDExame.class.getName());

    /**
     * Creates new form TelaCRUDExame
     */
    @Autowired
    private ExameIController controller;

    @Autowired
    private PacienteIController pacienteController;

    @Autowired
    private UnidadeSaudeIController unidadeSaudeController;

    @Autowired
    private EspecialidadeIController especialidadeController;

    private Long idSelecionado;

    private List<Paciente> pacientes = new ArrayList<>();
    private List<UnidadeSaude> unidadesSaude = new ArrayList<>();

    public TelaCRUDExame() {
        initComponents();
        configurarTabela();
        configurarEventos();
    }

    public java.awt.Container obterPainel() {
        return getContentPane();
    }

    private void configurarTabela() {
        tblExames.setModel(new DefaultTableModel(
                new Object[]{"ID", "Paciente", "Unidade de Saúde",
                    "Especialidade", "Data"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblExames.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnCadastrar.addActionListener(e -> cadastrar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());

        tblExames.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        selecionarRegistro();
                    }
                });
    }

    public void carregarCombos() {
        pacientes = pacienteController.findAll();
        unidadesSaude = unidadeSaudeController.findAll();

        cmbPaciente.removeAllItems();
        cmbUnidadeSaude.removeAllItems();
        txtEspecialidade.removeAllItems();

        for (Paciente paciente : pacientes) {
            cmbPaciente.addItem(paciente.getNome()
                    + " - SUS: " + paciente.getCartaoSus());
        }

        for (UnidadeSaude unidade : unidadesSaude) {
            cmbUnidadeSaude.addItem(unidade.getNome()
                    + " - CNES: " + unidade.getCnes());
        }

        for (Especialidade especialidade
                : especialidadeController.findAll()) {

            txtEspecialidade.addItem(especialidade.getNome());
        }

        limparCampos();
    }

    public void carregarTabela() {
        DefaultTableModel modelo
                = (DefaultTableModel) tblExames.getModel();

        modelo.setRowCount(0);

        for (Exame exame : controller.findAll()) {
            modelo.addRow(new Object[]{
                exame.getId(),
                exame.getPaciente() != null
                ? exame.getPaciente().getNome()
                : "Não informado",
                exame.getUnidadeSaude() != null
                ? exame.getUnidadeSaude().getNome()
                : "Não informado",
                exame.getEspecialidade(),
                exame.getData()
            });
        }
    }

    private Exame buscarExame(Long id) {
        for (Exame exame : controller.findAll()) {
            if (id.equals(exame.getId())) {
                return exame;
            }
        }

        throw new IllegalArgumentException(
                "Exame não encontrado.");
    }

    private void validarCampos() {
        if (cmbPaciente.getSelectedIndex() < 0) {
            throw new IllegalArgumentException(
                    "Selecione um paciente.");
        }

        if (cmbUnidadeSaude.getSelectedIndex() < 0) {
            throw new IllegalArgumentException(
                    "Selecione uma unidade de saúde.");
        }

        if (txtEspecialidade.getSelectedItem() == null) {
            throw new IllegalArgumentException(
                    "Selecione uma especialidade.");
        }

        if (txtData.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a data no formato dd/MM/yyyy.");
        }
    }

    private void preencherExame(Exame exame) {
        validarCampos();

        exame.setPaciente(
                pacientes.get(cmbPaciente.getSelectedIndex()));

        exame.setUnidadeSaude(
                unidadesSaude.get(
                        cmbUnidadeSaude.getSelectedIndex()));

        exame.setEspecialidade(
                txtEspecialidade.getSelectedItem().toString());

        exame.setData(txtData.getText().trim());
    }

    private void cadastrar() {
        try {
            validarCampos();

            Exame exame = new Exame(
                    txtEspecialidade.getSelectedItem().toString(),
                    txtData.getText().trim());

            preencherExame(exame);

            controller.save(exame);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Exame cadastrado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtData,
                    "Selecione um exame na tabela.");
            return;
        }

        try {
            Exame exame = buscarExame(idSelecionado);

            preencherExame(exame);

            controller.update(exame);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Exame atualizado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtData,
                    "Selecione um exame na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                txtData,
                "Deseja excluir este exame?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Exame exame = buscarExame(idSelecionado);

            controller.delete(exame);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Exame excluído com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarRegistro() {
        int linha = tblExames.getSelectedRow();

        if (linha < 0) {
            idSelecionado = null;
            return;
        }

        try {
            idSelecionado = ((Number) tblExames.getValueAt(linha, 0))
                    .longValue();

            Exame exame = buscarExame(idSelecionado);

            txtData.setText(exame.getData());

            cmbPaciente.setSelectedIndex(-1);
            cmbUnidadeSaude.setSelectedIndex(-1);
            txtEspecialidade.setSelectedIndex(-1);

            txtEspecialidade.setSelectedItem(
                    exame.getEspecialidade());

            if (exame.getPaciente() != null) {
                for (int i = 0; i < pacientes.size(); i++) {
                    if (pacientes.get(i).getId().equals(
                            exame.getPaciente().getId())) {

                        cmbPaciente.setSelectedIndex(i);
                        break;
                    }
                }
            }

            if (exame.getUnidadeSaude() != null) {
                for (int i = 0; i < unidadesSaude.size(); i++) {
                    if (unidadesSaude.get(i).getId().equals(
                            exame.getUnidadeSaude().getId())) {

                        cmbUnidadeSaude.setSelectedIndex(i);
                        break;
                    }
                }
            }

        } catch (Exception e) {
            idSelecionado = null;

            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tblExames.clearSelection();

        idSelecionado = null;

        cmbPaciente.setSelectedIndex(-1);
        cmbUnidadeSaude.setSelectedIndex(-1);
        txtEspecialidade.setSelectedIndex(-1);

        txtData.setText("");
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
        lblPaciente = new javax.swing.JLabel();
        cmbPaciente = new javax.swing.JComboBox<>();
        lblUnidadeSaude = new javax.swing.JLabel();
        cmbUnidadeSaude = new javax.swing.JComboBox<>();
        lblEspecialidade = new javax.swing.JLabel();
        txtEspecialidade = new javax.swing.JComboBox<>();
        lblData = new javax.swing.JLabel();
        txtData = new javax.swing.JTextField();
        btnCadastrar = new javax.swing.JButton();
        btnAtualizar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblExames = new javax.swing.JTable();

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

        lblTitulo.setText("Exames");

        lblPaciente.setText("Paciente:");

        cmbPaciente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblUnidadeSaude.setText("Unidade de Saúde:");

        cmbUnidadeSaude.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblEspecialidade.setText("Especialidade:");

        txtEspecialidade.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblData.setText("Data:");

        btnCadastrar.setText("Cadastrar");

        btnAtualizar.setText("Atualizar");

        btnExcluir.setText("Excluir");

        tblExames.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Paciente", "Unidade de Saúde", "Especialidade", "Data"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Long.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblExames);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblEspecialidade)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtEspecialidade, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPaciente)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbPaciente, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCadastrar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAtualizar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExcluir))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 598, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUnidadeSaude)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbUnidadeSaude, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblData)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtData, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaciente)
                    .addComponent(cmbPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUnidadeSaude)
                    .addComponent(cmbUnidadeSaude, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEspecialidade)
                    .addComponent(txtEspecialidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblData)
                    .addComponent(txtData, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar)
                    .addComponent(btnAtualizar)
                    .addComponent(btnExcluir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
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
        java.awt.EventQueue.invokeLater(() -> new TelaCRUDExame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JComboBox<String> cmbPaciente;
    private javax.swing.JComboBox<String> cmbUnidadeSaude;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblEspecialidade;
    private javax.swing.JLabel lblPaciente;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUnidadeSaude;
    private javax.swing.JTable tblExames;
    private javax.swing.JTextField txtData;
    private javax.swing.JComboBox<String> txtEspecialidade;
    // End of variables declaration//GEN-END:variables
}
