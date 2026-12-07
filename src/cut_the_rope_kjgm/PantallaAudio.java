/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

public class PantallaAudio extends Pantalla {

    public PantallaAudio() {
        initComponents();
        configurarVentana();
    }

    private boolean cargando = false;   // evita guardar mientras se llenan los controles

    @Override
    public void actualizarTextos() {
        cargando = true;
        Usuario u = GestorUsuarios.usuarioActual;
        String[] pistas = new String[6];
        for (int i = 0; i < 6; i++) {
            pistas[i] = Textos.t("Pista ") + (i + 1);
        }
        cmbMenu.setModel(new javax.swing.DefaultComboBoxModel<>(pistas));
        cmbMapa.setModel(new javax.swing.DefaultComboBoxModel<>(pistas));
        cmbMenu.setSelectedIndex(u.pistaMenuElegida() - 1);
        cmbMapa.setSelectedIndex(u.pistaMapaElegida() - 1);
        sldMusica.setValue(u.volumenMusica);
        sldEfectos.setValue(u.volumenEfectos);
        chkMusica.setSelected(!u.musicaDesactivada);
        chkSilencio.setSelected(u.silenciado);
        actualizarEtiquetas();
        cargando = false;
    }

    private void actualizarEtiquetas() {
        lblVolMusica.setText(Textos.t("Volumen de la música: ") + sldMusica.getValue() + "%");
        lblVolEfectos.setText(Textos.t("Volumen de los efectos: ") + sldEfectos.getValue() + "%");
    }

    // aplica los cambios al audio y los guarda en el perfil
    private void aplicarYGuardar(boolean guardar) {
        Usuario u = GestorUsuarios.usuarioActual;
        GestorAudio.aplicarPreferencias(u);
        if (guardar) {
            GestorUsuarios.guardar(u);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblTxtMenu = new javax.swing.JLabel();
        cmbMenu = new javax.swing.JComboBox<>();
        btnPreviaMenu = new javax.swing.JButton();
        lblTxtMapa = new javax.swing.JLabel();
        cmbMapa = new javax.swing.JComboBox<>();
        btnPreviaMapa = new javax.swing.JButton();
        lblVolMusica = new javax.swing.JLabel();
        sldMusica = new javax.swing.JSlider();
        lblVolEfectos = new javax.swing.JLabel();
        sldEfectos = new javax.swing.JSlider();
        chkMusica = new javax.swing.JCheckBox();
        chkSilencio = new javax.swing.JCheckBox();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Audio"); // NOI18N

        lblTxtMenu.setText("Música del menú"); // NOI18N

        cmbMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMenuActionPerformed(evt);
            }
        });

        btnPreviaMenu.setText("Probar"); // NOI18N
        btnPreviaMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviaMenuActionPerformed(evt);
            }
        });

        lblTxtMapa.setText("Música del mapa"); // NOI18N

        cmbMapa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMapaActionPerformed(evt);
            }
        });

        btnPreviaMapa.setText("Probar"); // NOI18N
        btnPreviaMapa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviaMapaActionPerformed(evt);
            }
        });

        lblVolMusica.setText("Volumen de la música: 70%"); // NOI18N

        sldMusica.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                sldMusicaStateChanged(evt);
            }
        });

        lblVolEfectos.setText("Volumen de los efectos: 70%"); // NOI18N

        sldEfectos.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                sldEfectosStateChanged(evt);
            }
        });

        chkMusica.setText("Música activada"); // NOI18N
        chkMusica.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkMusicaActionPerformed(evt);
            }
        });

        chkSilencio.setText("Silenciar todo"); // NOI18N
        chkSilencio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSilencioActionPerformed(evt);
            }
        });

        btnVolver.setText("Volver"); // NOI18N
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(lblTxtMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(cmbMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(220, 220, 220)
                .addComponent(btnPreviaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(lblTxtMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(cmbMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(220, 220, 220)
                .addComponent(btnPreviaMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(lblVolMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(sldMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(lblVolEfectos, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(sldEfectos, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(chkMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(chkSilencio, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(lblTxtMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(cmbMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(btnPreviaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(118, 118, 118)
                .addComponent(lblTxtMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(138, 138, 138)
                .addComponent(cmbMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(138, 138, 138)
                .addComponent(btnPreviaMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(190, 190, 190)
                .addComponent(lblVolMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(210, 210, 210)
                .addComponent(sldMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(250, 250, 250)
                .addComponent(lblVolEfectos, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(270, 270, 270)
                .addComponent(sldEfectos, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(320, 320, 320)
                .addComponent(chkMusica, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(350, 350, 350)
                .addComponent(chkSilencio, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(500, 500, 500)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMenuActionPerformed
        if (cargando) return;
        GestorUsuarios.usuarioActual.pistaMenu = cmbMenu.getSelectedIndex() + 1;
        aplicarYGuardar(true);
    }//GEN-LAST:event_cmbMenuActionPerformed

    private void btnPreviaMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviaMenuActionPerformed
        GestorAudio.reproducirMusica(GestorAudio.pista(cmbMenu.getSelectedIndex() + 1));
    }//GEN-LAST:event_btnPreviaMenuActionPerformed

    private void cmbMapaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMapaActionPerformed
        if (cargando) return;
        GestorUsuarios.usuarioActual.pistaMapa = cmbMapa.getSelectedIndex() + 1;
        aplicarYGuardar(true);
    }//GEN-LAST:event_cmbMapaActionPerformed

    private void btnPreviaMapaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviaMapaActionPerformed
        GestorAudio.reproducirMusica(GestorAudio.pista(cmbMapa.getSelectedIndex() + 1));
    }//GEN-LAST:event_btnPreviaMapaActionPerformed

    private void sldMusicaStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_sldMusicaStateChanged
        if (cargando) return;
        GestorUsuarios.usuarioActual.volumenMusica = sldMusica.getValue();
        actualizarEtiquetas();
        aplicarYGuardar(!sldMusica.getValueIsAdjusting());
    }//GEN-LAST:event_sldMusicaStateChanged

    private void sldEfectosStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_sldEfectosStateChanged
        if (cargando) return;
        GestorUsuarios.usuarioActual.volumenEfectos = sldEfectos.getValue();
        actualizarEtiquetas();
        aplicarYGuardar(!sldEfectos.getValueIsAdjusting());
        if (!sldEfectos.getValueIsAdjusting()) {
            GestorAudio.efecto("clic");   // para escuchar el nuevo volumen
        }
    }//GEN-LAST:event_sldEfectosStateChanged

    private void chkMusicaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkMusicaActionPerformed
        GestorUsuarios.usuarioActual.musicaDesactivada = !chkMusica.isSelected();
        aplicarYGuardar(true);
    }//GEN-LAST:event_chkMusicaActionPerformed

    private void chkSilencioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSilencioActionPerformed
        GestorUsuarios.usuarioActual.silenciado = chkSilencio.isSelected();
        aplicarYGuardar(true);
    }//GEN-LAST:event_chkSilencioActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        GestorAudio.musicaMenu();   // vuelve la musica normal del menu
        Navegador.regresar();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTxtMenu;
    private javax.swing.JComboBox<String> cmbMenu;
    private javax.swing.JButton btnPreviaMenu;
    private javax.swing.JLabel lblTxtMapa;
    private javax.swing.JComboBox<String> cmbMapa;
    private javax.swing.JButton btnPreviaMapa;
    private javax.swing.JLabel lblVolMusica;
    private javax.swing.JSlider sldMusica;
    private javax.swing.JLabel lblVolEfectos;
    private javax.swing.JSlider sldEfectos;
    private javax.swing.JCheckBox chkMusica;
    private javax.swing.JCheckBox chkSilencio;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
