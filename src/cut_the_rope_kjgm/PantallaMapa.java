/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cut_the_rope_kjgm;

import FIsicasYMas.*;

/**
 *
 * @author kendr
 */
public class PantallaMapa extends Pantalla{

    private LienzoMapa lienzo; // el dibujo del mapa va dentro de pnlMapa

    public PantallaMapa(){
        initComponents();
        configurarVentana();
        lienzo=new LienzoMapa();
        pnlMapa.setLayout(new java.awt.BorderLayout());
        pnlMapa.add(lienzo,java.awt.BorderLayout.CENTER);
        lienzo.setAlClic(n->abrirNivel(n));
    }

    @Override
    public void actualizarTextos(){
        Usuario u=GestorUsuarios.usuarioActual;
        Partida p=GestorPartidas.partidaActual;
        lblNombre.setText(u.nombreCompleto);
        javax.swing.ImageIcon icono=Imagenes.avatar(u.avatar,44);
        lblAvatar.setIcon(icono);
        lblAvatar.setText("");
        lblPartida.setText(Textos.t("Partida ")+p.espacio);
        lblPuntaje.setText(Textos.t("Puntaje: ")+p.puntaje);
        lblVidas.setText(Textos.t("Vidas: ")+p.vidas);
        lienzo.setPartida(p);
        GestorAudio.musicaMapa();

        // si se acaba de desbloquear un nivel, se anima el camino
        int nuevo=GestorPartidas.nivelRecienDesbloqueado;
        GestorPartidas.nivelRecienDesbloqueado=0;
        if(nuevo>0){
            lienzo.animarDesbloqueo(nuevo);
            mostrarMensaje(Textos.t("Nivel desbloqueado!"),true);
        }else if(p.juegoCompletado()){
            mostrarMensaje(Textos.t("Completaste todos los niveles!"),true);
        }else{
            lblMensaje.setText("");
        }
        lienzo.iniciar();
    }

    private void mostrarMensaje(String texto,boolean ok){
        lblMensaje.setForeground(ok?new java.awt.Color(0,150,0):java.awt.Color.RED);
        lblMensaje.setText(texto);
    }

    // Se llama al tocar un nivel en el mapa
    private void abrirNivel(int nivel){
        Partida p=GestorPartidas.partidaActual;
        if(!p.desbloqueado(nivel)){
            GestorAudio.efecto("fallo");
            mostrarMensaje(Textos.t("Nivel bloqueado: supera el anterior"),false);
            return;
        }
        GestorPartidas.nivelActual=nivel;
        if(Nivel.crear(nivel)!=null){
            Navegador.irA(new PantallaJuego(nivel)); // nivel ya hecho
        }else{
            Navegador.irA(new PantallaNivelPrueba(nivel)); // todavia en construccion
        }
    }

    // Al ocultar la pantalla se detiene la animacion
    @Override
    public void ocultar(){
        super.ocultar();
        lienzo.detener();
    }

    @Override
    public void liberarRecursos(){
        lienzo.detener();
        GestorAudio.musicaMenu(); // al salir del mapa vuelve la musica del menu
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblAvatar = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        lblPartida = new javax.swing.JLabel();
        lblPuntaje = new javax.swing.JLabel();
        lblVidas = new javax.swing.JLabel();
        pnlMapa = new javax.swing.JPanel();
        lblMensaje = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

lblAvatar.setBackground(new java.awt.Color(230, 230, 230));
lblAvatar.setOpaque(true);
        lblAvatar.setText(""); // NOI18N

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNombre.setText(""); // NOI18N

        lblPartida.setText(""); // NOI18N

        lblPuntaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPuntaje.setText(""); // NOI18N

        lblVidas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVidas.setText(""); // NOI18N

        javax.swing.GroupLayout pnlMapaLayout = new javax.swing.GroupLayout(pnlMapa);
        pnlMapa.setLayout(pnlMapaLayout);
        pnlMapaLayout.setHorizontalGroup(
            pnlMapaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 324, Short.MAX_VALUE)
        );
        pnlMapaLayout.setVerticalGroup(
            pnlMapaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 450, Short.MAX_VALUE)
        );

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
                .addGap(15, 15, 15)
                .addComponent(lblAvatar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addComponent(lblPartida, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(225, 225, 225)
                .addComponent(lblPuntaje, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(225, 225, 225)
                .addComponent(lblVidas, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(pnlMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 324, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 324, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblAvatar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(lblPartida, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblPuntaje, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(lblVidas, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(65, 65, 65)
                .addComponent(pnlMapa, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(520, 520, 520)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(548, 548, 548)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        Navegador.regresar();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblPartida;
    private javax.swing.JLabel lblPuntaje;
    private javax.swing.JLabel lblVidas;
    private javax.swing.JPanel pnlMapa;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
