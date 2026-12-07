/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Constantes de la fisica y funciones de geometria
public final class Fisica{

    public static final double GRAVEDAD=1100.0; // pixeles por segundo al cuadrado
    public static final double AMORTIGUACION=0.9990; // pierde un poco de velocidad
    public static final int ITERACIONES=40; // que tan rigida es la cuerda
    public static final double DT=1.0/60.0; // paso de tiempo fijo
    public static final double ANCHO_MUNDO=334;
    public static final double ALTO_MUNDO=520;

    private Fisica(){
    }

    private static double orientacion(double px,double py,double qx,double qy,double rx,double ry){
        return (qx-px)*(ry-py)-(qy-py)*(rx-px);
    }

    public static double distanciaPuntoSegmento(double px,double py,double ax,double ay,double bx,double by){
        double dx=bx-ax;
        double dy=by-ay;
        double largo2=dx*dx+dy*dy;
        double t=0;
        if(largo2>0){
            t=((px-ax)*dx+(py-ay)*dy)/largo2;
            t=Math.max(0,Math.min(1,t));
        }
        double cx=ax+t*dx;
        double cy=ay+t*dy;
        return Math.hypot(px-cx,py-cy);
    }

    // true si el segmento A-B corta (o pasa muy cerca de) el segmento C-D
    public static boolean seCruzan(double ax,double ay,double bx,double by,
            double cx,double cy,double dx,double dy,double tolerancia){
        double d1=orientacion(cx,cy,dx,dy,ax,ay);
        double d2=orientacion(cx,cy,dx,dy,bx,by);
        double d3=orientacion(ax,ay,bx,by,cx,cy);
        double d4=orientacion(ax,ay,bx,by,dx,dy);
        if(((d1>0&&d2<0)||(d1<0&&d2>0))&&((d3>0&&d4<0)||(d3<0&&d4>0))){
            return true;
        }
        return distanciaPuntoSegmento(ax,ay,cx,cy,dx,dy)<=tolerancia
                ||distanciaPuntoSegmento(bx,by,cx,cy,dx,dy)<=tolerancia
                ||distanciaPuntoSegmento(cx,cy,ax,ay,bx,by)<=tolerancia
                ||distanciaPuntoSegmento(dx,dy,ax,ay,bx,by)<=tolerancia;
    }
}
