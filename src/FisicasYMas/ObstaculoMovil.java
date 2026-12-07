package FIsicasYMas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/**
 *
 * @author kendr
 */
// Obstaculo que va y viene (una plataforma o muro movil). Es un Obstaculo, asi que el dulce rebota igual.
// Se mueve con un seno: ampX y ampY son cuanto se aleja de su posicion inicial (en pixeles).
public class ObstaculoMovil extends Obstaculo{

    private final double x0;
    private final double y0;
    private final double ampX;
    private final double ampY;
    private final double periodo; // segundos que tarda en ir y volver
    private final double fase; // en radianes, para que no todos empiecen igual
    private double tiempo=0;

    public ObstaculoMovil(double x,double y,double ancho,double alto,double ampX,double ampY,double periodo,double fase){
        super(x,y,ancho,alto);
        this.x0=x;
        this.y0=y;
        this.ampX=ampX;
        this.ampY=ampY;
        this.periodo=periodo;
        this.fase=fase;
    }

    @Override
    public void actualizar(double dt){
        tiempo+=dt;
        double s=Math.sin(2*Math.PI*tiempo/periodo+fase);
        x=x0+ampX*s;
        y=y0+ampY*s;
    }

    @Override
    public void dibujar(Graphics2D g){
        // riel por donde se mueve
        double cx=getAncho()/2;
        double cy=getAlto()/2;
        g.setColor(new Color(255,255,255,120));
        g.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1f,new float[]{4f,6f},0f));
        g.draw(new Line2D.Double(x0-ampX+cx,y0-ampY+cy,x0+ampX+cx,y0+ampY+cy));
        super.dibujar(g);
    }
}
