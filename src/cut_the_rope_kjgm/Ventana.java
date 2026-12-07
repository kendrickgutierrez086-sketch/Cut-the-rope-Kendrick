/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

import java.util.Stack;
import javax.swing.JFrame;

public class Ventana extends JFrame {

    public static final int ANCHO=360;
    public static final int ALTO=640;
    private Stack<Pantalla> pila=new Stack<>();

    public Ventana() {
        setTitle("Cut the Rope");
        setSize(ANCHO, ALTO);
        setResizable(false); //phone
        setLocationRelativeTo(null); //pc
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
    }

    public void irA(Pantalla nueva) {
        if (!pila.isEmpty()) {
            pila.peek().ocultar();            
        }
        pila.push(nueva);               
        mostrarPantallaActual();
    }

    public void regresar() {
        if (pila.size()>1) {
            Pantalla actual=pila.pop();       
            actual.liberarRecursos();
            getContentPane().remove(actual);
            mostrarPantallaActual();
        }
    }

    private void mostrarPantallaActual() {
        Pantalla actual=pila.peek();
        getContentPane().removeAll();
        actual.setBounds(0, 0, ANCHO, ALTO);
        actual.setVisible(true);
        actual.mostrar();
        getContentPane().add(actual);
        revalidate();
        repaint();
    }
}