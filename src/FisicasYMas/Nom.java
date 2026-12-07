/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// Nom, el personaje que se come el dulce. (x, y) es el centro de su boca.
public class Nom extends ElementoJuego{

    // ---- Medidas del dibujo (se pueden cambiar para ajustar las imagenes) ----
    private static final int ANCHO_SPRITE=120; // caja donde cabe Om-nom.png
    private static final int ALTO_SPRITE=110;
    private static final double ALTURA_BOCA=0.62; // la boca esta al 62% de la altura del dibujo
    private static final int ANCHO_PUESTO=130; // caja donde cabe Puesto.png
    private static final int ALTO_PUESTO=96;
    private static final int SOLAPE_BASE=15; // cuantos pixeles de los pies de Nom entran en la plataforma
    private static final int SOLAPE_PUESTO=25; // si no se encuentra la plataforma: cuanto tapa Nom la parte de arriba
    private static final int MAX_COMIENDO_MS=3500; // tope de duracion del gif

    private volatile boolean bocaAbierta=false;
    private volatile boolean comiendo=false;
    private long inicioComer=0;
    private AnimacionGif animacion;
    private int filaPuesto=-2; // fila donde empieza la plataforma del puesto (-2 = sin calcular, -1 = no se encontro)

    public Nom(double x,double y){
        super(x,y);
    }

    // Abre la boca cuando el dulce esta cerca
    public void mirarA(double cx,double cy){
        bocaAbierta=Math.hypot(cx-x,cy-y)<130;
    }

    public boolean come(Caramelo c){
        return Math.hypot(c.getX()-x,c.getY()-y)<34;
    }

    // Empieza la animacion de comer (eating-om-nom.gif)
    public void comer(){
        comiendo=true;
        inicioComer=System.currentTimeMillis();
        animacion=Recursos.gif("eating-om-nom.gif");
        if(animacion!=null){
            animacion=animacion.ajustada(ANCHO_SPRITE,ALTO_SPRITE);
            animacion.iniciar();
        }
    }

    public boolean isComiendo(){
        return comiendo;
    }

    // true cuando ya termino de reproducirse el gif (o paso un momento si no hay gif)
    public boolean terminoDeComer(){
        if(!comiendo){
            return false;
        }
        long duracion=animacion!=null?Math.min(animacion.getTotalMs(),MAX_COMIENDO_MS):600;
        return System.currentTimeMillis()-inicioComer>=duracion;
    }

    @Override
    public void actualizar(double dt){
        // Nom no se mueve: su animacion depende del reloj
    }

    @Override
    public void dibujar(Graphics2D g){
        double base=y+(1-ALTURA_BOCA)*ALTO_SPRITE; // donde apoya Nom

        // el puesto va detras, como si Nom estuviera sentado encima
        BufferedImage puesto=Recursos.ajustada("Puesto.png",ANCHO_PUESTO,ALTO_PUESTO);
        if(puesto!=null){
            if(filaPuesto==-2){
                filaPuesto=Recursos.filaSuperficie(puesto);
            }
            // si se encontro la plataforma, su borde de arriba queda justo donde Nom apoya los pies
            int arriba=filaPuesto>=0?(int)(base-SOLAPE_BASE-filaPuesto):(int)(base-SOLAPE_PUESTO);
            g.drawImage(puesto,(int)(x-puesto.getWidth()/2.0),arriba,null);
        }

        BufferedImage dibujo;
        if(comiendo&&animacion!=null){
            dibujo=animacion.cuadroActual();
        }else if(bocaAbierta||comiendo){
            dibujo=Recursos.ajustada("Bocaabierta.png",ANCHO_SPRITE,ALTO_SPRITE);
        }else{
            dibujo=Recursos.ajustada("Om-nom.png",ANCHO_SPRITE,ALTO_SPRITE);
        }
        if(dibujo==null){
            // si falta la imagen se dibuja un circulo verde para que el juego no se rompa
            g.setColor(new Color(110,190,70));
            g.fill(new Ellipse2D.Double(x-50,y-60,100,100));
            return;
        }
        g.drawImage(dibujo,(int)(x-dibujo.getWidth()/2.0),(int)(base-dibujo.getHeight()),null);
    }
}
