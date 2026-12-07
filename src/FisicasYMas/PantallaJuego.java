/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;
//a
import cut_the_rope_kjgm.*;

/**
 *
 * @author kendr
 */
public class PantallaJuego extends Pantalla{

    private int numeroNivel;
    private Nivel nivel;
    private JuegoCutTheRope juego;
    private LienzoJuego lienzo;
    private HiloLogica hiloLogica;
    private HiloTemporizador hiloTemporizador;
    private javax.swing.Timer reloj; // Timer de Swing: refresca la pantalla desde el hilo grafico
    private boolean iniciado=false;
    private boolean finMostrado=false;

    // Lo escribe PantallaPausa: 0 = reanudar, 1 = reiniciar nivel, 2 = guardar y salir
    public static int accionPausa=0;

    public PantallaJuego(int numeroNivel){
        this.numeroNivel=numeroNivel;
        initComponents();
        configurarVentana();
        lienzo=new LienzoJuego();
        pnlJuego.setLayout(new java.awt.BorderLayout());
        pnlJuego.add(lienzo,java.awt.BorderLayout.CENTER);
        reloj=new javax.swing.Timer(33,e->tick());
    }

    @Override
    public void actualizarTextos(){
        Usuario u=GestorUsuarios.usuarioActual;
        lblNombre.setText(u.nombreCompleto);
        javax.swing.ImageIcon icono=Imagenes.avatar(u.avatar,44);
        lblAvatar.setIcon(icono);
        lblAvatar.setText("");
        lblNivel.setText(Textos.t("Nivel ")+numeroNivel);
        lblNombreNivel.setText(LienzoMapa.nombreNivel(numeroNivel));
        if(!iniciado){
            iniciarJuego();
        }else{
            // se vuelve de la pantalla de pausa
            int accion=accionPausa;
            accionPausa=0;
            if(accion==1){
                reiniciar();
            }else if(accion==2){
                guardarYSalir();
            }else{
                reanudar();
            }
        }
        actualizarHUD();
    }

    private void iniciarJuego(){
        nivel=Nivel.crear(numeroNivel);
        juego=new JuegoCutTheRope(nivel);
        lienzo.setJuego(juego);
        hiloLogica=new HiloLogica(juego); // hilo 1: logica y eventos
        hiloTemporizador=new HiloTemporizador(juego); // hilo 2: temporizador
        hiloLogica.start();
        hiloTemporizador.start();
        reloj.start();
        iniciado=true;
        finMostrado=false;
        GestorAudio.reproducirMusica(GestorAudio.pistaNivel(numeroNivel)); // hilo 3: audio
    }

    private void pausarHilos(boolean valor){
        hiloLogica.pausar(valor);
        hiloTemporizador.pausar(valor);
    }

    private void reanudar(){
        pausarHilos(false);
        reloj.start();
        GestorAudio.reproducirMusica(GestorAudio.pistaNivel(numeroNivel));
    }

    private void reiniciar(){
        juego.reiniciarTodo();
        finMostrado=false;
        reanudar();
    }

    private void guardarYSalir(){
        Partida p=GestorPartidas.partidaActual;
        p.tiempoSegundos+=juego.getSegundos();
        GestorPartidas.guardar(p);
        // se hace despues, para no cambiar de pantalla mientras esta pantalla se esta mostrando
        javax.swing.SwingUtilities.invokeLater(()->Navegador.regresar());
    }

    // Se ejecuta cada 33 ms en el hilo grafico
    private void tick(){
        lienzo.avanzarRastro();
        actualizarHUD();
        lienzo.repaint();
        JuegoCutTheRope.Estado e=juego.getEstado();
        if(e==JuegoCutTheRope.Estado.GANADO&&!finMostrado&&juego.getNom().terminoDeComer()){
            finMostrado=true;
            terminarVictoria();
        }else if(e==JuegoCutTheRope.Estado.PERDIDO&&!finMostrado){
            finMostrado=true;
            terminarDerrota();
        }
    }

    private void actualizarHUD(){
        if(juego==null){
            return;
        }
        lblPuntaje.setText(Textos.t("Puntaje: ")+juego.getPuntajeParcial());
        lblVidas.setText(Textos.t("Vidas: ")+juego.getVidas());
        lblFallos.setText(Textos.t("Fallos: ")+juego.getFallos());
        // si el nivel tiene tiempo limite se muestra el tiempo que queda
        int limite=nivel.getLimiteSegundos();
        if(limite>0){
            lblTiempo.setText(formatoTiempo(Math.max(0,limite-juego.getSegundos())));
        }else{
            lblTiempo.setText(formatoTiempo(juego.getSegundos()));
        }
    }

    private String formatoTiempo(int s){
        return String.format("%02d:%02d",s/60,s%60);
    }

    private void terminarVictoria(){
        pausarHilos(true);
        reloj.stop();
        int segundos=juego.getSegundos();
        int puntaje=juego.getPuntajeFinal();
        Partida p=GestorPartidas.partidaActual;
        p.tiempoSegundos+=segundos;
        GestorPartidas.completarNivel(p,numeroNivel,puntaje,juego.getEstrellasMapa());
        String resumen=Textos.t("Nivel superado!")+Textos.t("\n\n")
                +Textos.t("Tiempo: ")+formatoTiempo(segundos)+Textos.t("\n")
                +Textos.t("Fallos: ")+juego.getFallos()+Textos.t("\n")
                +Textos.t("Cortes: ")+juego.getCortes()+Textos.t("\n")
                +Textos.t("Estrellas: ")+juego.getEstrellasRecogidas()+"/"+juego.getEstrellasTotales()+Textos.t("\n")
                +Textos.t("Puntaje: ")+puntaje;
        javax.swing.JOptionPane.showMessageDialog(this,resumen,Textos.t("Resumen del nivel"),
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
        Navegador.regresar();
        Anuncios.mostrarSiCorresponde(); // ventana de anuncio aparte, si el jugador no la desactivo
    }

    private void terminarDerrota(){
        pausarHilos(true);
        reloj.stop();
        Partida p=GestorPartidas.partidaActual;
        p.tiempoSegundos+=juego.getSegundos();
        GestorPartidas.guardar(p);
        Object[] opciones={Textos.t("Reintentar"),Textos.t("Volver al mapa")};
        int limite=nivel.getLimiteSegundos();
        String motivo=(limite>0&&juego.getSegundos()>=limite)?Textos.t("Se acabo el tiempo."):Textos.t("Te quedaste sin vidas.");
        int r=javax.swing.JOptionPane.showOptionDialog(this,motivo,Textos.t("Nivel perdido"),
                javax.swing.JOptionPane.DEFAULT_OPTION,javax.swing.JOptionPane.WARNING_MESSAGE,
                null,opciones,opciones[0]);
        if(r==0){
            reiniciar();
        }else{
            Navegador.regresar();
        }
    }

    // Al ocultarse (por ejemplo al abrir la pausa) el juego y el tiempo se detienen
    @Override
    public void ocultar(){
        super.ocultar();
        if(iniciado){
            pausarHilos(true);
            reloj.stop();
        }
    }

    // Se llama al salir de esta pantalla: los hilos se detienen de forma ordenada
    @Override
    public void liberarRecursos(){
        reloj.stop();
        if(hiloLogica!=null){
            hiloLogica.detener();
        }
        if(hiloTemporizador!=null){
            hiloTemporizador.detener();
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblAvatar = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        lblNivel = new javax.swing.JLabel();
        lblNombreNivel = new javax.swing.JLabel();
        lblPuntaje = new javax.swing.JLabel();
        lblVidas = new javax.swing.JLabel();
        lblFallos = new javax.swing.JLabel();
        btnPausa = new javax.swing.JButton();
        lblTiempo = new javax.swing.JLabel();
        pnlJuego = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

lblAvatar.setBackground(new java.awt.Color(230, 230, 230));
lblAvatar.setOpaque(true);
        lblAvatar.setText(""); // NOI18N

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNombre.setText(""); // NOI18N

        lblNivel.setText(""); // NOI18N

        lblNombreNivel.setText(""); // NOI18N

        lblPuntaje.setText(""); // NOI18N

        lblVidas.setText(""); // NOI18N

        lblFallos.setText(""); // NOI18N

        btnPausa.setText("Pausa"); // NOI18N
        btnPausa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPausaActionPerformed(evt);
            }
        });

        lblTiempo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTiempo.setText("00:00"); // NOI18N

        javax.swing.GroupLayout pnlJuegoLayout = new javax.swing.GroupLayout(pnlJuego);
        pnlJuego.setLayout(pnlJuegoLayout);
        pnlJuegoLayout.setHorizontalGroup(
            pnlJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 334, Short.MAX_VALUE)
        );
        pnlJuegoLayout.setVerticalGroup(
            pnlJuegoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 524, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(lblAvatar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(lblNivel, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(lblNombreNivel, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(192, 192, 192)
                .addComponent(lblPuntaje, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(192, 192, 192)
                .addComponent(lblVidas, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(192, 192, 192)
                .addComponent(lblFallos, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(285, 285, 285)
                .addComponent(btnPausa, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(285, 285, 285)
                .addComponent(lblTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(pnlJuego, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(lblAvatar, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblNivel, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(lblNombreNivel, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(lblPuntaje, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblVidas, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addComponent(lblFallos, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addComponent(btnPausa, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lblTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(pnlJuego, javax.swing.GroupLayout.PREFERRED_SIZE, 524, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPausaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPausaActionPerformed
        if(juego.getEstado()!=JuegoCutTheRope.Estado.JUGANDO){
            return;
        }
        Navegador.irA(new PantallaPausa());
    }//GEN-LAST:event_btnPausaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblNivel;
    private javax.swing.JLabel lblNombreNivel;
    private javax.swing.JLabel lblPuntaje;
    private javax.swing.JLabel lblVidas;
    private javax.swing.JLabel lblFallos;
    private javax.swing.JButton btnPausa;
    private javax.swing.JLabel lblTiempo;
    private javax.swing.JPanel pnlJuego;
    // End of variables declaration//GEN-END:variables
}
