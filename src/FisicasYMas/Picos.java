package FIsicasYMas;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// Picos (Picos.png). Si el dulce los toca se pierde una vida. (x, y) es la esquina de arriba a la izquierda.
public class Picos extends ElementoJuego{

    private final double ancho;
    private final double alto;

    public Picos(double x,double y,double ancho){
        super(x,y);
        this.ancho=ancho;
        this.alto=ancho*59.0/136.0; // misma proporcion que la imagen
    }

    public double getAncho(){
        return ancho;
    }

    public double getAlto(){
        return alto;
    }

    // Choque del dulce con el rectangulo de los picos (un poco mas chico que el dibujo, para ser justo)
    public boolean tocaA(Caramelo c){
        double izq=x+5;
        double der=x+ancho-5;
        double arr=y+6;
        double aba=y+alto-6;
        double cx=Math.max(izq,Math.min(c.getX(),der));
        double cy=Math.max(arr,Math.min(c.getY(),aba));
        return Math.hypot(c.getX()-cx,c.getY()-cy)<c.getRadio()*0.8;
    }

    @Override
    public void actualizar(double dt){
        // no se mueve
    }

    @Override
    public void dibujar(Graphics2D g){
        BufferedImage img=Recursos.ajustada("Picos.png",(int) ancho,(int) alto);
        if(img!=null){
            g.drawImage(img,(int) Math.round(x+(ancho-img.getWidth())/2),(int) Math.round(y+(alto-img.getHeight())/2),null);
            return;
        }
        // si falta la imagen se dibujan triangulos grises
        int n=Math.max(1,(int)(ancho/34));
        double w=ancho/n;
        g.setColor(new Color(150,150,160));
        for(int i=0;i<n;i++){
            Path2D.Double p=new Path2D.Double();
            p.moveTo(x+i*w,y+alto);
            p.lineTo(x+i*w+w/2,y);
            p.lineTo(x+(i+1)*w,y+alto);
            p.closePath();
            g.fill(p);
        }
    }
}
