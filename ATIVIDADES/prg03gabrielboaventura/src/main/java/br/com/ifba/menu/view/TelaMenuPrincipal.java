/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.ifba.menu.view;

import org.springframework.stereotype.Component;
import br.com.ifba.especialidade.view.TelaCRUDEspecialidade;
import org.springframework.beans.factory.annotation.Autowired;
import javax.swing.JPanel;
import br.com.ifba.unidadesaude.view.TelaCRUDUnidadeSaude;
import br.com.ifba.medico.view.TelaCRUDMedico;
import br.com.ifba.receita.view.TelaCRUDReceita;
import br.com.ifba.usuario.view.TelaCRUDUsuario;
import br.com.ifba.paciente.view.TelaCRUDPaciente;
import br.com.ifba.consulta.view.TelaCRUDConsulta;
import br.com.ifba.exame.view.TelaCRUDExame;

/**
 *
 * @author gabri
 */
@Component
public class TelaMenuPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaMenuPrincipal.class.getName());

    @Autowired
    private TelaCRUDEspecialidade telaEspecialidade;
    @Autowired
    private TelaCRUDUnidadeSaude telaUnidadeSaude;
    @Autowired
    private TelaCRUDMedico telaMedico;
    @Autowired
    private TelaCRUDReceita telaReceita;
    @Autowired
    private TelaCRUDUsuario telaUsuario;
    @Autowired
    private TelaCRUDPaciente telaPaciente;
    @Autowired
    private TelaCRUDConsulta telaConsulta;
    @Autowired
    private TelaCRUDExame telaExame;
    @Autowired
    private TelaInicio telaInicio;

    /**
     * Creates new form TelaMenuPrincipal
     */
    private void configurarEventos() {
        btnInicio.addActionListener(e -> navegar("Inicio"));
        btnUsuarios.addActionListener(e -> navegar("Usuarios"));
        btnPacientes.addActionListener(e -> navegar("Pacientes"));
        btnConsultas.addActionListener(e -> navegar("Consultas"));
        btnExames.addActionListener(e -> navegar("Exames"));
        btnEspecialidades.addActionListener(e -> navegar("Especialidades"));
        btnUnidadesSaude.addActionListener(e -> navegar("UnidadesSaude"));
        btnMedicos.addActionListener(e -> navegar("Medicos"));
        btnReceitas.addActionListener(e -> navegar("Receitas"));
        btnSair.addActionListener(e -> navegar("Sair"));
    }

    private void navegar(String opcao) {

        switch (opcao) {

            case "Inicio":
                telaInicio.carregarDados();
                exibirPainel(telaInicio.obterPainel());
                break;

            case "Usuarios":
                telaUsuario.carregarUsuarios();
                exibirPainel(telaUsuario.obterPainel());
                break;

            case "Pacientes":
                telaPaciente.carregarTabela();
                exibirPainel(telaPaciente.obterPainel());
                break;

            case "Consultas":
                telaConsulta.carregarCombos();
                telaConsulta.carregarTabela();
                exibirPainel(telaConsulta.obterPainel());
                break;

            case "Exames":
                telaExame.carregarCombos();
                telaExame.carregarTabela();
                exibirPainel(telaExame.obterPainel());
                break;

            case "Especialidades":
                telaEspecialidade.carregarTabela();
                exibirPainel(telaEspecialidade.obterPainel());
                break;

            case "UnidadesSaude":
                telaUnidadeSaude.carregarTabela();
                exibirPainel(telaUnidadeSaude.obterPainel());
                break;

            case "Medicos":
                telaMedico.carregarCombos();
                telaMedico.carregarTabela();
                exibirPainel(telaMedico.obterPainel());
                break;

            case "Receitas":
                telaReceita.carregarCombos();
                telaReceita.carregarTabela();
                exibirPainel(telaReceita.obterPainel());
                break;

            case "Sair":
                sair();
                break;

            default:
                limparPainel();
                break;
        }
    }

    @jakarta.annotation.PostConstruct
    public void inicializar() {
        navegar("Inicio");
    }

    private void exibirModulo(String nome) {

        pnlConteudo.removeAll();

        javax.swing.JLabel titulo = new javax.swing.JLabel(nome);

        titulo.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 28));

        titulo.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        pnlConteudo.add(titulo, java.awt.BorderLayout.NORTH);

        pnlConteudo.revalidate();
        pnlConteudo.repaint();
    }

    private void exibirPainel(java.awt.Container painel) {
        pnlConteudo.removeAll();
        pnlConteudo.add(painel, java.awt.BorderLayout.CENTER);
        pnlConteudo.revalidate();
        pnlConteudo.repaint();
    }

    private void limparPainel() {
        pnlConteudo.removeAll();
        pnlConteudo.revalidate();
        pnlConteudo.repaint();
    }

    private void sair() {

        int resposta = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Deseja encerrar o sistema?",
                "Sair",
                javax.swing.JOptionPane.YES_NO_OPTION);

        if (resposta == javax.swing.JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public TelaMenuPrincipal() {
        initComponents();

        setTitle("Agenda SUS - Menu Principal");
        setLocationRelativeTo(null);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        pnlConteudo.setLayout(new java.awt.BorderLayout());

        configurarEventos();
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
        pnlCabecalho = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlMenu = new javax.swing.JPanel();
        btnUsuarios = new javax.swing.JButton();
        btnMedicos = new javax.swing.JButton();
        btnInicio = new javax.swing.JButton();
        btnConsultas = new javax.swing.JButton();
        btnExames = new javax.swing.JButton();
        btnPacientes = new javax.swing.JButton();
        btnUnidadesSaude = new javax.swing.JButton();
        btnEspecialidades = new javax.swing.JButton();
        btnReceitas = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();
        pnlConteudo = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlCabecalho.setBackground(new java.awt.Color(7, 89, 133));

        lblTitulo.setBackground(new java.awt.Color(255, 255, 255));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("AGENDA SUS");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblSubtitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitulo.setText("Sistema de gerenciamento de saúde");

        javax.swing.GroupLayout pnlCabecalhoLayout = new javax.swing.GroupLayout(pnlCabecalho);
        pnlCabecalho.setLayout(pnlCabecalhoLayout);
        pnlCabecalhoLayout.setHorizontalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addGroup(pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(217, 217, 217)
                        .addComponent(lblTitulo))
                    .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                        .addGap(199, 199, 199)
                        .addComponent(lblSubtitulo)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlCabecalhoLayout.setVerticalGroup(
            pnlCabecalhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabecalhoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitulo)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlMenu.setBackground(new java.awt.Color(12, 74, 110));

        btnUsuarios.setBackground(new java.awt.Color(7, 89, 133));
        btnUsuarios.setForeground(new java.awt.Color(255, 255, 255));
        btnUsuarios.setText("\tUsuários");
        btnUsuarios.setBorderPainted(false);
        btnUsuarios.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUsuarios.setFocusPainted(false);
        btnUsuarios.setOpaque(true);
        btnUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUsuariosActionPerformed(evt);
            }
        });

        btnMedicos.setBackground(new java.awt.Color(7, 89, 133));
        btnMedicos.setForeground(new java.awt.Color(255, 255, 255));
        btnMedicos.setText("Médicos");
        btnMedicos.setBorderPainted(false);
        btnMedicos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMedicos.setFocusPainted(false);
        btnMedicos.setOpaque(true);
        btnMedicos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMedicosActionPerformed(evt);
            }
        });

        btnInicio.setBackground(new java.awt.Color(7, 89, 133));
        btnInicio.setForeground(new java.awt.Color(255, 255, 255));
        btnInicio.setText("Início");
        btnInicio.setBorderPainted(false);
        btnInicio.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnInicio.setFocusPainted(false);
        btnInicio.setOpaque(true);
        btnInicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInicioActionPerformed(evt);
            }
        });

        btnConsultas.setBackground(new java.awt.Color(7, 89, 133));
        btnConsultas.setForeground(new java.awt.Color(255, 255, 255));
        btnConsultas.setText("Consultas");
        btnConsultas.setBorderPainted(false);
        btnConsultas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnConsultas.setFocusPainted(false);
        btnConsultas.setOpaque(true);
        btnConsultas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultasActionPerformed(evt);
            }
        });

        btnExames.setBackground(new java.awt.Color(7, 89, 133));
        btnExames.setForeground(new java.awt.Color(255, 255, 255));
        btnExames.setText("Exames");
        btnExames.setBorderPainted(false);
        btnExames.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnExames.setFocusPainted(false);
        btnExames.setOpaque(true);
        btnExames.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExamesActionPerformed(evt);
            }
        });

        btnPacientes.setBackground(new java.awt.Color(7, 89, 133));
        btnPacientes.setForeground(new java.awt.Color(255, 255, 255));
        btnPacientes.setText("Pacientes");
        btnPacientes.setBorderPainted(false);
        btnPacientes.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPacientes.setFocusPainted(false);
        btnPacientes.setOpaque(true);
        btnPacientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPacientesActionPerformed(evt);
            }
        });

        btnUnidadesSaude.setBackground(new java.awt.Color(7, 89, 133));
        btnUnidadesSaude.setForeground(new java.awt.Color(255, 255, 255));
        btnUnidadesSaude.setText("Unidades de saúde");
        btnUnidadesSaude.setBorderPainted(false);
        btnUnidadesSaude.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUnidadesSaude.setFocusPainted(false);
        btnUnidadesSaude.setOpaque(true);
        btnUnidadesSaude.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUnidadesSaudeActionPerformed(evt);
            }
        });

        btnEspecialidades.setBackground(new java.awt.Color(7, 89, 133));
        btnEspecialidades.setForeground(new java.awt.Color(255, 255, 255));
        btnEspecialidades.setText("Especialidades");
        btnEspecialidades.setBorderPainted(false);
        btnEspecialidades.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEspecialidades.setFocusPainted(false);
        btnEspecialidades.setOpaque(true);
        btnEspecialidades.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEspecialidadesActionPerformed(evt);
            }
        });

        btnReceitas.setBackground(new java.awt.Color(7, 89, 133));
        btnReceitas.setForeground(new java.awt.Color(255, 255, 255));
        btnReceitas.setText("Receitas");
        btnReceitas.setBorderPainted(false);
        btnReceitas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnReceitas.setFocusPainted(false);
        btnReceitas.setOpaque(true);
        btnReceitas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReceitasActionPerformed(evt);
            }
        });

        btnSair.setBackground(new java.awt.Color(7, 89, 133));
        btnSair.setForeground(new java.awt.Color(255, 255, 255));
        btnSair.setText("Sair");
        btnSair.setBorderPainted(false);
        btnSair.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSair.setFocusPainted(false);
        btnSair.setOpaque(true);
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlMenuLayout = new javax.swing.GroupLayout(pnlMenu);
        pnlMenu.setLayout(pnlMenuLayout);
        pnlMenuLayout.setHorizontalGroup(
            pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnPacientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnMedicos, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnUnidadesSaude, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnEspecialidades, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnExames, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnConsultas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnUsuarios, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnInicio, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnReceitas, javax.swing.GroupLayout.DEFAULT_SIZE, 185, Short.MAX_VALUE)
                    .addComponent(btnSair, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlMenuLayout.setVerticalGroup(
            pnlMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btnInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnConsultas, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExames, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEspecialidades, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUnidadesSaude, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnMedicos, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnReceitas, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSair, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlConteudo.setBackground(new java.awt.Color(213, 245, 249));

        javax.swing.GroupLayout pnlConteudoLayout = new javax.swing.GroupLayout(pnlConteudo);
        pnlConteudo.setLayout(pnlConteudoLayout);
        pnlConteudoLayout.setHorizontalGroup(
            pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 447, Short.MAX_VALUE)
        );
        pnlConteudoLayout.setVerticalGroup(
            pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCabecalho, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlConteudo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlCabecalho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlMenu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlConteudo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSairActionPerformed

    private void btnUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsuariosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnUsuariosActionPerformed

    private void btnMedicosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMedicosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMedicosActionPerformed

    private void btnReceitasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReceitasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnReceitasActionPerformed

    private void btnInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnInicioActionPerformed

    private void btnConsultasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnConsultasActionPerformed

    private void btnExamesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExamesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnExamesActionPerformed

    private void btnPacientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPacientesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPacientesActionPerformed

    private void btnUnidadesSaudeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnidadesSaudeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnUnidadesSaudeActionPerformed

    private void btnEspecialidadesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEspecialidadesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEspecialidadesActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new TelaMenuPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConsultas;
    private javax.swing.JButton btnEspecialidades;
    private javax.swing.JButton btnExames;
    private javax.swing.JButton btnInicio;
    private javax.swing.JButton btnMedicos;
    private javax.swing.JButton btnPacientes;
    private javax.swing.JButton btnReceitas;
    private javax.swing.JButton btnSair;
    private javax.swing.JButton btnUnidadesSaude;
    private javax.swing.JButton btnUsuarios;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlCabecalho;
    private javax.swing.JPanel pnlConteudo;
    private javax.swing.JPanel pnlMenu;
    // End of variables declaration//GEN-END:variables
}
