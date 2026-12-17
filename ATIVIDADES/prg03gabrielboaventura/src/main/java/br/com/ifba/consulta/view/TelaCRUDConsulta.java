/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.consulta.view;

import br.com.ifba.consulta.controller.ConsultaIController;
import br.com.ifba.consulta.entity.Consulta;
import br.com.ifba.consulta.entity.StatusConsulta;
import br.com.ifba.paciente.controller.PacienteIController;
import br.com.ifba.paciente.entity.Paciente;
import br.com.ifba.medico.controller.MedicoIController;
import br.com.ifba.medico.entity.Medico;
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
public class TelaCRUDConsulta extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaCRUDConsulta.class.getName());

    /**
     * Creates new form TelaCRUDConsulta
     */
    @Autowired
    private ConsultaIController controller;

    @Autowired
    private PacienteIController pacienteController;

    @Autowired
    private MedicoIController medicoController;

    private Long idSelecionado;

    private List<Paciente> pacientes = new ArrayList<>();
    private List<Medico> medicos = new ArrayList<>();

    public TelaCRUDConsulta() {
        initComponents();
        configurarTabela();
        configurarEventos();
    }

    public java.awt.Container obterPainel() {
        return getContentPane();
    }

    private void configurarTabela() {
        tblConsultas.setModel(new DefaultTableModel(
                new Object[]{"ID", "Paciente", "Médico",
                    "Data", "Status"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblConsultas.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnCadastrar.addActionListener(e -> cadastrar());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());

        tblConsultas.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        selecionarRegistro();
                    }
                });
    }

    public void carregarCombos() {
        pacientes = pacienteController.findAll();
        medicos = medicoController.findAll();

        cmbPaciente.removeAllItems();
        cmbMedico.removeAllItems();
        cmbStatus.removeAllItems();

        for (Paciente paciente : pacientes) {
            cmbPaciente.addItem(paciente.getNome()
                    + " - SUS: " + paciente.getCartaoSus());
        }

        for (Medico medico : medicos) {
            cmbMedico.addItem(medico.getNome()
                    + " - " + medico.getCrm());
        }

        for (StatusConsulta status : StatusConsulta.values()) {
            cmbStatus.addItem(status.name());
        }

        limparCampos();
    }

    public void carregarTabela() {
        DefaultTableModel modelo
                = (DefaultTableModel) tblConsultas.getModel();

        modelo.setRowCount(0);

        for (Consulta consulta : controller.findAll()) {
            modelo.addRow(new Object[]{
                consulta.getId(),
                consulta.getPaciente() != null
                ? consulta.getPaciente().getNome()
                : "Não informado",
                consulta.getMedico() != null
                ? consulta.getMedico().getNome()
                : "Não informado",
                consulta.getData(),
                consulta.getStatus() != null
                ? consulta.getStatus().name()
                : ""
            });
        }
    }

    private Consulta buscarConsulta(Long id) {
        for (Consulta consulta : controller.findAll()) {
            if (id.equals(consulta.getId())) {
                return consulta;
            }
        }

        throw new IllegalArgumentException(
                "Consulta não encontrada.");
    }

    private void preencherConsulta(Consulta consulta) {
        int indicePaciente = cmbPaciente.getSelectedIndex();
        int indiceMedico = cmbMedico.getSelectedIndex();

        if (indicePaciente < 0) {
            throw new IllegalArgumentException(
                    "Selecione um paciente.");
        }

        if (indiceMedico < 0) {
            throw new IllegalArgumentException(
                    "Selecione um médico.");
        }

        if (txtData.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a data no formato dd/MM/yyyy.");
        }

        if (cmbStatus.getSelectedItem() == null) {
            throw new IllegalArgumentException(
                    "Selecione o status.");
        }

        Paciente paciente = pacientes.get(indicePaciente);
        Medico medico = medicos.get(indiceMedico);

        if (medico.getEspecialidade() == null) {
            throw new IllegalArgumentException(
                    "O médico não possui especialidade.");
        }

        consulta.setPaciente(paciente);
        consulta.setMedico(medico);

        consulta.setEspecialidade(
                medico.getEspecialidade().getNome());

        consulta.setData(txtData.getText().trim());

        consulta.setStatus(StatusConsulta.valueOf(
                cmbStatus.getSelectedItem().toString()));
    }

    private void cadastrar() {
        try {
            Consulta consulta = new Consulta(
                    StatusConsulta.AGENDADA);

            preencherConsulta(consulta);

            controller.save(consulta);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Consulta cadastrada com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtData,
                    "Selecione uma consulta na tabela.");
            return;
        }

        try {
            Consulta consulta = buscarConsulta(idSelecionado);

            preencherConsulta(consulta);

            controller.update(consulta);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Consulta atualizada com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(txtData,
                    "Selecione uma consulta na tabela.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                txtData,
                "Deseja excluir esta consulta?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Consulta consulta = buscarConsulta(idSelecionado);

            controller.delete(consulta);

            limparCampos();
            carregarTabela();

            JOptionPane.showMessageDialog(txtData,
                    "Consulta excluída com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(txtData,
                    e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarRegistro() {
        int linha = tblConsultas.getSelectedRow();

        if (linha < 0) {
            idSelecionado = null;
            return;
        }

        try {
            idSelecionado = ((Number) tblConsultas.getValueAt(linha, 0))
                    .longValue();

            Consulta consulta = buscarConsulta(idSelecionado);

            txtData.setText(consulta.getData());

            cmbPaciente.setSelectedIndex(-1);
            cmbMedico.setSelectedIndex(-1);
            cmbStatus.setSelectedIndex(-1);

            if (consulta.getStatus() != null) {
                cmbStatus.setSelectedItem(
                        consulta.getStatus().name());
            }

            if (consulta.getPaciente() != null) {
                for (int i = 0; i < pacientes.size(); i++) {
                    if (pacientes.get(i).getId().equals(
                            consulta.getPaciente().getId())) {

                        cmbPaciente.setSelectedIndex(i);
                        break;
                    }
                }
            }

            if (consulta.getMedico() != null) {
                for (int i = 0; i < medicos.size(); i++) {
                    if (medicos.get(i).getId().equals(
                            consulta.getMedico().getId())) {

                        cmbMedico.setSelectedIndex(i);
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
        tblConsultas.clearSelection();

        idSelecionado = null;

        cmbPaciente.setSelectedIndex(-1);
        cmbMedico.setSelectedIndex(-1);
        cmbStatus.setSelectedItem(
                StatusConsulta.AGENDADA.name());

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
        lblMedico = new javax.swing.JLabel();
        cmbMedico = new javax.swing.JComboBox<>();
        lblData = new javax.swing.JLabel();
        txtData = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        btnCadastrar = new javax.swing.JButton();
        btnAtualizar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblConsultas = new javax.swing.JTable();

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

        lblTitulo.setText("Consultas");

        lblPaciente.setText("Paciente:");

        cmbPaciente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblMedico.setText("Médico:");

        cmbMedico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblData.setText("Data:");

        lblStatus.setText("Status:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnCadastrar.setText("Cadastrar");

        btnAtualizar.setText("Atualizar");

        btnExcluir.setText("Excluir");

        tblConsultas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Paciente", "Médico", "Data", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Long.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblConsultas);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblMedico)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbMedico, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblStatus)
                                .addGap(18, 18, 18)
                                .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnCadastrar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnAtualizar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnExcluir))
                            .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblPaciente)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblData)
                                .addGap(28, 28, 28)
                                .addComponent(txtData, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPaciente)
                    .addComponent(cmbPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(cmbMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblMedico)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblData)
                    .addComponent(txtData, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatus)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCadastrar)
                    .addComponent(btnAtualizar)
                    .addComponent(btnExcluir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
        java.awt.EventQueue.invokeLater(() -> new TelaCRUDConsulta().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnCadastrar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JComboBox<String> cmbMedico;
    private javax.swing.JComboBox<String> cmbPaciente;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblMedico;
    private javax.swing.JLabel lblPaciente;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblConsultas;
    private javax.swing.JTextField txtData;
    // End of variables declaration//GEN-END:variables
}
