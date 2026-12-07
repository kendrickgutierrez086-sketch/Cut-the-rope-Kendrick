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

public class Navegador {

    private static Stack<Pantalla> pila=new Stack<>();

    public static void irA(Pantalla nueva) {
        if (!pila.isEmpty()) {
            Pantalla actual      =pila.peek();
            nueva.setLocation(actual.getLocation()); 
            actual.ocultar();
        }
        pila.push(nueva);//pila apila
        nueva.mostrar();
    }

    public static void regresar() {
        if (pila.size()>1) {
            Pantalla actual = pila.pop();
            actual.liberarRecursos();
            Pantalla anterior = pila.peek();
            anterior.setLocation(actual.getLocation());
            actual.dispose();
            anterior.mostrar();
        }
    }
}