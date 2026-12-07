/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

public abstract class Pantalla extends JFrame {

    //el icono que aparece en la barra de tareas y en las ventanas
    private static Image icono = cargarIcono();

    private static Image cargarIcono() {
        URL url=Pantalla.class.getResource("/imagenes/icono.png");
        if (url==null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }

    // Las pantallas del menu (paquete cut_the_rope_kjgm) llevan el fondo Fondom.png.
    // Las de juego (otro paquete) no. Se pone antes de que la subclase arme sus componentes.
    public Pantalla() {
        if (getClass().getPackageName().equals("cut_the_rope_kjgm")) {
            setContentPane(Decoracion.crearPanelFondo());
        }
    }

    protected void configurarVentana() {
        setSize(360, 640);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (icono != null) {
            setIconImage(icono);
        }
    }

    //
    public abstract void actualizarTextos();

    public void mostrar() {
        Decoracion.aplicar(getContentPane());        // fondo y titulo
        Textos.traducir(getContentPane());          // idioma botones
        GestorAudio.conectarClics(getContentPane()); // sonido botones
        actualizarTextos();
        setVisible(true);
    }

    //cambiar idioma de la ventana actual
    public void refrescarIdioma() {
        Textos.traducir(getContentPane());
        actualizarTextos();
    }

    public void ocultar() {
        setVisible(false);
    }

    public void liberarRecursos() {
    }
}
