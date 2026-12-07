/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/**
 *
 * @author kendr
 */
// Una cuerda hecha de varios nodos unidos por segmentos de largo fijo.
// El primer nodo esta fijo (ancla) y el ultimo es la particula del caramelo.
public class Cuerda extends ElementoJuego{

    private final Particula[] nodos;
    private final boolean[] cortado; // cortado[i] = el segmento entre el nodo i y el i+1
    private final double largoSegmento;
    private boolean cortada=false;
    private boolean despegada=false; // el pedazo cortado ya no esta unido al dulce
    private boolean activa=true;
    private double tiempoCorte=0;

    public Cuerda(double anclaX,double anclaY,Particula carameloP,int segmentos){
        this(anclaX,anclaY,carameloP,segmentos,1.0);
    }

    // holgura = 1.0: cuerda tensa. Mayor que 1: cuerda floja (mas larga que la distancia).
    public Cuerda(double anclaX,double anclaY,Particula carameloP,int segmentos,double holgura){
        super(anclaX,anclaY);
        nodos=new Particula[segmentos+1];
        cortado=new boolean[segmentos];
        double dx=carameloP.x-anclaX;
        double dy=carameloP.y-anclaY;
        double distancia=Math.sqrt(dx*dx+dy*dy);
        largoSegmento=distancia*holgura/segmentos;
        // si la cuerda esta floja, sus nodos empiezan en una curva que cuelga hacia abajo
        double flecha=0;
        double px=0;
        double py=0;
        if(holgura>1.0001){
            flecha=Math.sqrt((distancia*holgura-distancia)*3*distancia/8);
            px=-dy/distancia;
            py=dx/distancia;
            if(py<0){
                px=-px;
                py=-py;
            }
        }
        nodos[0]=new Particula(anclaX,anclaY,0);
        for(int i=1;i<segmentos;i++){
            double t=(double) i/segmentos;
            double caida=4*flecha*t*(1-t);
            nodos[i]=new Particula(anclaX+dx*t+px*caida,anclaY+dy*t+py*caida,1.0);
        }
        nodos[segmentos]=carameloP;
    }

    @Override
    public void actualizar(double dt){
        if(!activa){
            return;
        }
        // el ultimo nodo es el caramelo: lo mueve el propio caramelo
        for(int i=1;i<nodos.length-1;i++){
            nodos[i].integrar(dt);
        }
        if(cortada){
            tiempoCorte+=dt;
            if(tiempoCorte>0.7){
                activa=false; // el pedazo cortado desaparece
            }
        }
    }

    // Mantiene cada segmento con su largo (se llama varias veces por cuadro)
    public void resolver(){
        if(!activa){
            return;
        }
        for(int i=0;i<cortado.length;i++){
            if(cortado[i]||(despegada&&i==cortado.length-1)){
                continue;
            }
            Particula a=nodos[i];
            Particula b=nodos[i+1];
            double dx=b.x-a.x;
            double dy=b.y-a.y;
            double d=Math.sqrt(dx*dx+dy*dy);
            double w=a.invMasa+b.invMasa;
            if(d==0||w==0){
                continue;
            }
            double dif=(d-largoSegmento)/d;
            a.x+=dx*dif*(a.invMasa/w);
            a.y+=dy*dif*(a.invMasa/w);
            b.x-=dx*dif*(b.invMasa/w);
            b.y-=dy*dif*(b.invMasa/w);
        }
    }

    // Corta el primer segmento que cruce la linea del mouse. Devuelve el segmento o -1.
    public int cortar(double x1,double y1,double x2,double y2){
        if(!activa||cortada){
            return -1;
        }
        for(int i=0;i<cortado.length;i++){
            Particula a=nodos[i];
            Particula b=nodos[i+1];
            if(Fisica.seCruzan(x1,y1,x2,y2,a.x,a.y,b.x,b.y,5)){
                cortado[i]=true;
                cortada=true;
                despegada=true; // el pedazo que colgaba del dulce se suelta y cae
                return i;
            }
        }
        return -1;
    }

    // RECURSIVIDAD: un nodo esta conectado al ancla si ningun segmento entre el y el ancla esta cortado.
    // Caso base 1: el nodo 0 es el ancla. Caso base 2: el segmento anterior esta cortado.
    public boolean conectadaAlAncla(int nodo){
        if(nodo==0){
            return true;
        }
        if(cortado[nodo-1]){
            return false;
        }
        return conectadaAlAncla(nodo-1);
    }

    // true si la cuerda todavia sostiene al caramelo (el ultimo nodo)
    public boolean sostieneCaramelo(){
        return activa&&conectadaAlAncla(nodos.length-1);
    }

    public Particula getNodo(int i){
        return nodos[i];
    }

    public int getCantidadNodos(){
        return nodos.length;
    }

    public boolean isActiva(){
        return activa;
    }

    @Override
    public void dibujar(Graphics2D g){
        if(!activa){
            return;
        }
        float alfa=1f;
        if(cortada){
            alfa=(float) Math.max(0,1-tiempoCorte/0.7);
        }
        g.setStroke(new BasicStroke(4.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0.47f,0.31f,0.16f,alfa));
        for(int i=0;i<cortado.length;i++){
            if(!cortado[i]){
                g.draw(new Line2D.Double(nodos[i].x,nodos[i].y,nodos[i+1].x,nodos[i+1].y));
            }
        }
        // clavo del ancla
        g.setColor(new Color(70,70,75));
        g.fill(new Ellipse2D.Double(x-7,y-7,14,14));
        g.setColor(new Color(150,150,160));
        g.fill(new Ellipse2D.Double(x-3,y-3,6,6));
    }
}
