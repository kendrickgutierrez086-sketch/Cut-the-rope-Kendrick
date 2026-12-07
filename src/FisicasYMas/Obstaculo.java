/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// Obstaculo fijo (un muro o una plataforma). El dulce rebota en el. Usa la imagen Muro.png.
public class Obstaculo extends ElementoJuego{

    private final double ancho;
    private final double alto;
    private BufferedImage dibujo; // la imagen ya ajustada al tamano del obstaculo
    private boolean imagenCargada=false;

    public Obstaculo(double x,double y,double ancho,double alto){
        super(x,y);
        this.ancho=ancho;
        this.alto=alto;
    }

    public double getAncho(){
        return ancho;
    }

    public double getAlto(){
        return alto;
    }

    @Override
    public void actualizar(double dt){
        // no se mueve
    }

    // Saca al dulce del obstaculo y lo hace rebotar un poco
    public void resolver(Caramelo c){
        Particula p=c.getParticula();
        double r=c.getRadio();
        double vx=p.x-p.px; // velocidad antes de corregir la posicion
        double vy=p.y-p.py;
        // punto del rectangulo mas cercano al centro del dulce
        double cx=Math.max(x,Math.min(p.x,x+ancho));
        double cy=Math.max(y,Math.min(p.y,y+alto));
        double dx=p.x-cx;
        double dy=p.y-cy;
        double d2=dx*dx+dy*dy;
        if(d2>=r*r){
            return; // no lo toca
        }
        double nx;
        double ny;
        double penetracion;
        if(d2>1e-9){
            double d=Math.sqrt(d2);
            nx=dx/d;
            ny=dy/d;
            penetracion=r-d;
        }else{
            // el centro quedo dentro del rectangulo: sale por el lado mas cercano
            double izq=p.x-x;
            double der=x+ancho-p.x;
            double arr=p.y-y;
            double aba=y+alto-p.y;
            double m=Math.min(Math.min(izq,der),Math.min(arr,aba));
            if(m==izq){
                nx=-1;
                ny=0;
            }else if(m==der){
                nx=1;
                ny=0;
            }else if(m==arr){
                nx=0;
                ny=-1;
            }else{
                nx=0;
                ny=1;
            }
            penetracion=m+r;
        }
        p.x+=nx*penetracion;
        p.y+=ny*penetracion;
        // rebote: se invierte la parte de la velocidad que va contra el obstaculo
        double vn=vx*nx+vy*ny;
        if(vn<0){
            double rebote=0.35;
            vx-=(1+rebote)*vn*nx;
            vy-=(1+rebote)*vn*ny;
            // friccion: pierde un poco de velocidad a lo largo de la superficie
            double tx=-ny;
            double ty=nx;
            double vt=vx*tx+vy*ty;
            vx-=vt*0.04*tx;
            vy-=vt*0.04*ty;
        }
        p.px=p.x-vx;
        p.py=p.y-vy;
    }

    @Override
    public void dibujar(Graphics2D g){
        if(!imagenCargada){
            imagenCargada=true;
            BufferedImage img=Recursos.imagenPrimera("Muro.png","Muro+.png");
            if(img!=null){
                dibujo=Recursos.escalar(img,(int) ancho,(int) alto);
            }
        }
        // sombra
        g.setColor(new Color(0,0,0,45));
        g.fill(new RoundRectangle2D.Double(x+4,y+5,ancho,alto,8,8));
        if(dibujo!=null){
            g.drawImage(dibujo,(int) x,(int) y,null);
        }else{
            g.setColor(new Color(214,184,130));
            g.fill(new RoundRectangle2D.Double(x,y,ancho,alto,8,8));
        }
        g.setColor(new Color(120,90,50));
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(x,y,ancho,alto,8,8));
    }
}
