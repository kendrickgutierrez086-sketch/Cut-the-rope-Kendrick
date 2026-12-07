/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// La estrella que hay que recoger (estrella.png)
public class Estrella extends ElementoJuego{

    private final double radio=18;
    private boolean recogida=false;
    private double fase=0;

    public Estrella(double x,double y){
        super(x,y);
    }

    public boolean isRecogida(){
        return recogida;
    }

    public void recoger(){
        recogida=true;
    }

    public boolean tocaA(Caramelo c){
        return !recogida&&Math.hypot(c.getX()-x,c.getY()-y)<radio+c.getRadio()*0.8;
    }

    @Override
    public void actualizar(double dt){
        fase+=dt*4;
    }

    // Dibuja una estrella de radio r con la imagen (o con una forma dibujada si falta la imagen).
    // llena = false la dibuja apagada (para las estrellas que faltan por recoger).
    public static void dibujarEstrella(Graphics2D g,double cx,double cy,double r,boolean llena){
        int tam=(int) Math.round(r*2);
        BufferedImage img=Recursos.ajustada("estrella.png",tam,tam);
        if(img!=null){
            java.awt.Composite anterior=g.getComposite();
            if(!llena){
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.35f));
            }
            g.drawImage(img,(int) Math.round(cx-img.getWidth()/2.0),(int) Math.round(cy-img.getHeight()/2.0),null);
            g.setComposite(anterior);
            return;
        }
        Path2D.Double p=new Path2D.Double();
        for(int i=0;i<10;i++){
            double radioPunta=(i%2==0)?r:r*0.45;
            double a=Math.PI/5*i-Math.PI/2;
            double px=cx+radioPunta*Math.cos(a);
            double py=cy+radioPunta*Math.sin(a);
            if(i==0){
                p.moveTo(px,py);
            }else{
                p.lineTo(px,py);
            }
        }
        p.closePath();
        g.setColor(llena?new Color(255,205,30):new Color(255,255,255,120));
        g.fill(p);
        g.setColor(new Color(150,105,20));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(p);
    }

    @Override
    public void dibujar(Graphics2D g){
        if(recogida){
            return;
        }
        double pulso=1+0.08*Math.sin(fase);
        dibujarEstrella(g,x,y,radio*pulso,true);
    }
}
