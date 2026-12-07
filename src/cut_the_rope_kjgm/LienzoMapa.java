/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cut_the_rope_kjgm;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import FIsicasYMas.Recursos;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// Dibuja el mapa: camino, niveles, candados y estrellas. Se coloca dentro de PantallaMapa.
public class LienzoMapa extends JPanel{

    // Posicion de cada nivel (fraccion del ancho y del alto), de abajo hacia arriba
    // Los niveles van en una sola columna vertical, de abajo hacia arriba
    private static final double[][] POS={
        {0.34,0.86},{0.34,0.68},{0.34,0.50},{0.34,0.32},{0.34,0.14}
    };
    private static final String[] NOMBRES={
        "Primer corte","Pendulo","Muro","Burbujas","Movimiento"
    };
    private static final int RADIO=26;

    private Partida partida;
    private IntConsumer alClic; // se llama al tocar un nivel
    private final Timer reloj; // Timer de Swing: corre en el hilo grafico
    private double fase=0; // para el brillo del nivel disponible
    private int nivelAnimado=0; // nivel cuyo camino se esta iluminando (0 = ninguno)
    private double progreso=1; // avance de la animacion, de 0 a 1

    public LienzoMapa(){
        setOpaque(true);
        reloj=new Timer(40,e->{
            fase+=0.15;
            if(nivelAnimado>0){
                progreso=Math.min(1,progreso+0.025);
                if(progreso>=1){
                    nivelAnimado=0;
                }
            }
            repaint();
        });
        addMouseListener(new MouseAdapter(){
            @Override
            public void mouseClicked(MouseEvent e){
                int n=nivelEn(e.getX(),e.getY());
                if(n>0&&alClic!=null){
                    alClic.accept(n);
                }
            }
        });
        addMouseMotionListener(new MouseAdapter(){
            @Override
            public void mouseMoved(MouseEvent e){
                int n=nivelEn(e.getX(),e.getY());
                boolean abierto=n>0&&partida!=null&&partida.desbloqueado(n);
                setCursor(Cursor.getPredefinedCursor(abierto?Cursor.HAND_CURSOR:Cursor.DEFAULT_CURSOR));
            }
        });
    }

    public void setPartida(Partida p){
        partida=p;
        repaint();
    }

    public void setAlClic(IntConsumer accion){
        alClic=accion;
    }

    public void animarDesbloqueo(int nivel){
        nivelAnimado=nivel;
        progreso=0;
    }

    public void iniciar(){
        if(!reloj.isRunning()){
            reloj.start();
        }
    }

    public void detener(){
        reloj.stop();
    }

    public static String nombreNivel(int nivel){
        return Textos.t(NOMBRES[nivel-1]);
    }

    // ---------- Posiciones ----------
    private double x(int i){
        return POS[i][0]*getWidth();
    }

    private double y(int i){
        return POS[i][1]*getHeight();
    }

    // Devuelve el nivel (1 a 5) que esta en ese punto, o 0 si no hay ninguno
    private int nivelEn(int px,int py){
        for(int i=0;i<POS.length;i++){
            if(Math.hypot(px-x(i),py-y(i))<=RADIO+6){
                return i+1;
            }
        }
        return 0;
    }

    // Un punto de la curva que une el nivel i con el i+1 (t va de 0 a 1)
    private Point2D.Double punto(int i,double t){
        double x0=x(i),y0=y(i),x1=x(i+1),y1=y(i+1);
        double ym=(y0+y1)/2;
        double u=1-t;
        double px=u*u*u*x0+3*u*u*t*x0+3*u*t*t*x1+t*t*t*x1;
        double py=u*u*u*y0+3*u*u*t*ym+3*u*t*t*ym+t*t*t*y1;
        return new Point2D.Double(px,py);
    }

    private void trazar(Graphics2D g,int seg,double hasta){
        Path2D.Double ruta=new Path2D.Double();
        int pasos=40;
        int n=(int) Math.round(pasos*hasta);
        for(int k=0;k<=n;k++){
            Point2D.Double p=punto(seg,k/(double) pasos);
            if(k==0){
                ruta.moveTo(p.x,p.y);
            }else{
                ruta.lineTo(p.x,p.y);
            }
        }
        g.draw(ruta);
    }

    // Un nivel se ve desbloqueado, pero no mientras su camino se esta iluminando
    private boolean abierto(int nivel){
        return partida.desbloqueado(nivel)&&!(nivel==nivelAnimado&&progreso<0.95);
    }

    // ---------- Dibujo ----------
    @Override
    protected void paintComponent(Graphics g0){
        Graphics2D g=(Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w=getWidth();
        int h=getHeight();
        g.setClip(new RoundRectangle2D.Double(0,0,w,h,28,28));

        // fondo: la imagen FondoMapa.png (si no existe, se dibuja cielo y pasto)
        BufferedImage fondo=Recursos.imagen("FondoMapa.png");
        if(fondo!=null){
            Recursos.dibujarCubriendo(g,fondo,w,h);
        }else{
            g.setPaint(new GradientPaint(0,0,new Color(135,200,245),0,h,new Color(165,222,120)));
            g.fillRect(0,0,w,h);
            g.setColor(new Color(255,255,255,170));
            nube(g,w*0.12,h*0.05);
            nube(g,w*0.62,h*0.21);
            nube(g,w*0.10,h*0.62);
            g.setColor(new Color(110,190,95));
            g.fill(new Ellipse2D.Double(-w*0.35,h*0.90,w,h*0.5));
            g.setColor(new Color(95,175,85));
            g.fill(new Ellipse2D.Double(w*0.30,h*0.94,w,h*0.5));
        }

        if(partida==null){
            g.dispose();
            return;
        }

        // camino apagado (todo) y camino iluminado (lo que ya se desbloqueo)
        g.setStroke(new BasicStroke(14f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(205,185,150,210));
        for(int i=0;i<POS.length-1;i++){
            trazar(g,i,1);
        }
        for(int i=0;i<POS.length-1;i++){
            int siguiente=i+2;
            double hasta=0;
            if(siguiente==nivelAnimado){
                hasta=progreso;
            }else if(partida.desbloqueado(siguiente)){
                hasta=1;
            }
            if(hasta>0){
                g.setStroke(new BasicStroke(14f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255,200,50));
                trazar(g,i,hasta);
                g.setStroke(new BasicStroke(5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255,240,170));
                trazar(g,i,hasta);
            }
        }

        for(int i=0;i<POS.length;i++){
            dibujarNivel(g,i+1);
        }
        g.dispose();
    }

    private void nube(Graphics2D g,double x,double y){
        g.fill(new Ellipse2D.Double(x,y+8,50,22));
        g.fill(new Ellipse2D.Double(x+12,y,36,28));
        g.fill(new Ellipse2D.Double(x+30,y+6,40,24));
    }

    private void dibujarNivel(Graphics2D g,int n){
        double cx=x(n-1);
        double cy=y(n-1);
        boolean completado=partida.completado(n);
        boolean abierto=abierto(n);

        // sombra
        g.setColor(new Color(0,0,0,50));
        g.fill(new Ellipse2D.Double(cx-RADIO+3,cy-RADIO+5,RADIO*2,RADIO*2));

        // aro que brilla en el nivel disponible
        if(abierto&&!completado){
            double extra=7+3*Math.sin(fase);
            g.setColor(new Color(255,200,60,120));
            g.fill(new Ellipse2D.Double(cx-RADIO-extra,cy-RADIO-extra,
                    (RADIO+extra)*2,(RADIO+extra)*2));
        }

        // circulo del nivel: verde = completado, naranja = disponible, gris = bloqueado
        Color color;
        if(completado){
            color=new Color(80,180,90);
        }else if(abierto){
            color=new Color(255,150,40);
        }else{
            color=new Color(150,150,150);
        }
        g.setColor(color);
        g.fill(new Ellipse2D.Double(cx-RADIO,cy-RADIO,RADIO*2,RADIO*2));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4f));
        g.draw(new Ellipse2D.Double(cx-RADIO,cy-RADIO,RADIO*2,RADIO*2));

        if(abierto){
            g.setFont(new Font("SansSerif",Font.BOLD,24));
            FontMetrics fm=g.getFontMetrics();
            String num=String.valueOf(n);
            g.drawString(num,(int)(cx-fm.stringWidth(num)/2.0),(int)(cy+fm.getAscent()/2.0-2));
        }else{
            // candado
            g.fill(new RoundRectangle2D.Double(cx-9,cy-2,18,14,4,4));
            g.setStroke(new BasicStroke(3f));
            g.drawArc((int) cx-6,(int) cy-12,12,14,0,180);
        }

        // nombre del nivel, y si ya se completo sus estrellas y puntaje (a la derecha del circulo)
        String nombre=nombreNivel(n);
        g.setFont(new Font("SansSerif",Font.BOLD,12));
        FontMetrics fm=g.getFontMetrics();
        int tx=(int)(cx+RADIO+14);
        int tw=fm.stringWidth(nombre);
        int alto=completado?46:26;
        int ancho=completado?Math.max(tw+12,108):tw+12;
        int arriba=(int)(cy-alto/2.0);
        g.setColor(new Color(255,255,255,205));
        g.fillRoundRect(tx-6,arriba,ancho,alto,14,14);
        g.setColor(new Color(60,60,60));
        g.drawString(nombre,tx+1,arriba+17);
        if(completado){
            for(int k=0;k<3;k++){
                estrella(g,tx+7+k*16,arriba+32,6.5,k<partida.estrellasDe(n));
            }
            String pts=partida.puntajeDe(n)+" pts";
            g.setFont(new Font("SansSerif",Font.BOLD,11));
            g.setColor(new Color(60,60,60));
            g.drawString(pts,tx+58,arriba+36);
        }
    }

    private void estrella(Graphics2D g,double cx,double cy,double r,boolean llena){
        Path2D.Double p=new Path2D.Double();
        for(int i=0;i<10;i++){
            double radio=(i%2==0)?r:r*0.45;
            double a=Math.PI/5*i-Math.PI/2;
            double px=cx+radio*Math.cos(a);
            double py=cy+radio*Math.sin(a);
            if(i==0){
                p.moveTo(px,py);
            }else{
                p.lineTo(px,py);
            }
        }
        p.closePath();
        g.setColor(llena?new Color(255,200,30):new Color(255,255,255,200));
        g.fill(p);
        g.setColor(new Color(140,100,20));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(p);
    }
}
