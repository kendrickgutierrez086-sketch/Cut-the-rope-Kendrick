package cut_the_rope_kjgm;

public class PantallaPartidas extends Pantalla {

    //+continuar, -eliminar
    private boolean modoEliminar;

    public PantallaPartidas(boolean modoEliminar) {
        this.modoEliminar = modoEliminar;
        initComponents();
        configurarVentana();
    }

    @Override
    public void actualizarTextos() {
        lblMensaje.setText("");
        if (modoEliminar) {
            lblTitulo.setText(Textos.t("Eliminar partida"));
        } else {
            lblTitulo.setText(Textos.t("Continuar partida"));
        }
        refrescarBotones();
    }

    private void refrescarBotones() {
        Partida[] todas = GestorPartidas.cargarTodas();
        pintarBoton(btnPartida1, 1, todas[0]);
        pintarBoton(btnPartida2, 2, todas[1]);
        pintarBoton(btnPartida3, 3, todas[2]);
    }

    private void pintarBoton(javax.swing.JButton btn, int numero, Partida p) {
        if (p==null) {
            btn.setText(Textos.t("Partida ") + numero + Textos.t(" (vacía)"));
            btn.setEnabled(false);
        }else{
            btn.setText("<html><center>" + Textos.t("Partida ")+numero+" - "+p.fechaTexto()+"<br>"+Textos.t("Nivel ")+p.nivelAlcanzado+" | "+p.puntaje+Textos.t(" pts")+"<br>"+Textos.t("Tiempo: ")+p.tiempoTexto()+"</center></html>");
            btn.setEnabled(true);
        }
    }

    private void elegir(int espacio) {
        Partida p=GestorPartidas.cargar(espacio);
        if (p==null) {
            lblMensaje.setText(Textos.t("La partida está vacia o dañada"));
            refrescarBotones();
            return;
        }
        if (modoEliminar) {
            int r=javax.swing.JOptionPane.showConfirmDialog(this,
                    Textos.t("¿Eliminar la partida ")+espacio+Textos.t("?\nEsto no se puede deshacer."), Textos.t("Confirmar"), javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
            if (r == javax.swing.JOptionPane.YES_OPTION) {
                GestorPartidas.eliminar(espacio);
                refrescarBotones();
                lblMensaje.setText(Textos.t("Partida ") + espacio + Textos.t(" eliminada"));
            }
        } else {
            GestorPartidas.partidaActual=p;
            Navegador.irA(new PantallaMapa());
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        btnPartida1 = new javax.swing.JButton();
        btnPartida2 = new javax.swing.JButton();
        btnPartida3 = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Continuar partida"); // NOI18N

        btnPartida1.setText("Partida 1"); // NOI18N
        btnPartida1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPartida1ActionPerformed(evt);
            }
        });

        btnPartida2.setText("Partida 2"); // NOI18N
        btnPartida2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPartida2ActionPerformed(evt);
            }
        });

        btnPartida3.setText("Partida 3"); // NOI18N
        btnPartida3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPartida3ActionPerformed(evt);
            }
        });

        lblMensaje.setForeground(new java.awt.Color(255, 0, 0));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMensaje.setText(""); // NOI18N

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
                .addComponent(btnPartida1, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnPartida2, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnPartida3, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(110, 110, 110)
                .addComponent(btnPartida1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(195, 195, 195)
                .addComponent(btnPartida2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(280, 280, 280)
                .addComponent(btnPartida3, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(370, 370, 370)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(480, 480, 480)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPartida1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPartida1ActionPerformed
        elegir(1);
    }//GEN-LAST:event_btnPartida1ActionPerformed

    private void btnPartida2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPartida2ActionPerformed
        elegir(2);
    }//GEN-LAST:event_btnPartida2ActionPerformed

    private void btnPartida3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPartida3ActionPerformed
        elegir(3);
    }//GEN-LAST:event_btnPartida3ActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        Navegador.regresar();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JButton btnPartida1;
    private javax.swing.JButton btnPartida2;
    private javax.swing.JButton btnPartida3;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
