/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// El dulce (Dulce.png). Gira un poco mientras se balancea y cae.
public class Caramelo extends ElementoJuego{

    private final Particula particula;
    private final double radio=20;
    private double angulo=0;
    private boolean visible=true;

    public Caramelo(double x,double y){
        super(x,y);
        particula=new Particula(x,y,1.0/3.0); // pesa mas que los nodos de la cuerda
    }

    public Particula getParticula(){
        return particula;
    }

    public double getRadio(){
        return radio;
    }

    // El dulce desaparece cuando Nom se lo come
    public void ocultar(){
        visible=false;
    }

    @Override
    public void actualizar(double dt){
        particula.integrar(dt);
        // gira segun hacia donde se mueve
        angulo+=(particula.x-particula.px)*0.03+(particula.y-particula.py)*0.004;
        sincronizar();
    }

    // copia la posicion de la particula (despues de que las cuerdas la acomodan)
    public void sincronizar(){
        x=particula.x;
        y=particula.y;
    }

    @Override
    public void dibujar(Graphics2D g){
        if(!visible){
            return;
        }
        int tam=(int)(radio*2.2);
        BufferedImage dulce=Recursos.ajustada("Dulce.png",tam,tam);
        if(dulce==null){
            g.setColor(new Color(225,45,60));
            g.fill(new Ellipse2D.Double(x-radio,y-radio,radio*2,radio*2));
            return;
        }
        AffineTransform t=AffineTransform.getTranslateInstance(x,y);
        t.rotate(angulo);
        t.translate(-dulce.getWidth()/2.0,-dulce.getHeight()/2.0);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(dulce,t,null);
    }
}
