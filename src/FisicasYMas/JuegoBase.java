/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author kendr
 */
// Clase base abstracta: define lo que todo juego debe hacer.
public abstract class JuegoBase{

    protected final List<ElementoJuego> elementos=new ArrayList<>();
    // Todos los hilos usan este objeto para no tocar los datos al mismo tiempo
    protected final Object candado=new Object();

    public abstract void iniciar();

    public abstract void actualizar(double dt);

    public abstract void dibujar(Graphics2D g);

    public abstract boolean verificarVictoria();

    public Object getCandado(){
        return candado;
    }
}
