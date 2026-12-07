/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Graphics2D;

/**
 *
 * @author kendr
 */
// Clase base de todo lo que aparece en el nivel (caramelo, cuerda, estrella, monstruo...)
public abstract class ElementoJuego{

    protected double x;
    protected double y;

    public ElementoJuego(double x,double y){
        this.x=x;
        this.y=y;
    }

    public abstract void actualizar(double dt);

    public abstract void dibujar(Graphics2D g);

    public double getX(){
        return x;
    }

    public double getY(){
        return y;
    }
}
