/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import javax.swing.JPanel;

/**
 *
 * @author kendr
 */
// Dibuja el juego y recibe el mouse. Se coloca dentro de PantallaJuego.
public class LienzoJuego extends JPanel{

    private JuegoCutTheRope juego;
    private final LinkedList<double[]> rastro=new LinkedList<>(); // puntos del arrastre (en el mundo)
    private boolean arrastrando=false;
    private double ultimoX;
    private double ultimoY;

    public LienzoJuego(){
        setOpaque(true);
        MouseAdapter raton=new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e){
                double[] p=aMundo(e.getX(),e.getY());
                arrastrando=true;
                ultimoX=p[0];
                ultimoY=p[1];
                rastro.clear();
                rastro.add(p);
                enviarCorte(p[0]-4,p[1]-4,p[0]+4,p[1]+4);
                enviarPinchazo(p[0],p[1]);
            }

            @Override
            public void mouseDragged(MouseEvent e){
                if(!arrastrando){
                    return;
                }
                double[] p=aMundo(e.getX(),e.getY());
                enviarCorte(ultimoX,ultimoY,p[0],p[1]);
                ultimoX=p[0];
                ultimoY=p[1];
                rastro.add(p);
                if(rastro.size()>14){
                    rastro.removeFirst();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e){
                arrastrando=false;
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setJuego(JuegoCutTheRope juego){
        this.juego=juego;
        rastro.clear();
    }

    // El mouse solo agrega un evento a la cola. El hilo de logica hace el corte.
    private void enviarCorte(double x1,double y1,double x2,double y2){
        if(juego!=null&&juego.getEstado()==JuegoCutTheRope.Estado.JUGANDO){
            juego.publicar(EventoJuego.corte(x1,y1,x2,y2));
        }
    }

    // El clic tambien es un evento de la cola: sirve para reventar burbujas
    private void enviarPinchazo(double x,double y){
        if(juego!=null&&juego.getEstado()==JuegoCutTheRope.Estado.JUGANDO){
            juego.publicar(EventoJuego.pinchar(x,y));
        }
    }

    // El rastro del mouse se va borrando solo
    public void avanzarRastro(){
        if(!arrastrando&&!rastro.isEmpty()){
            rastro.removeFirst();
        }
    }

    private double escala(){
        return Math.min(getWidth()/Fisica.ANCHO_MUNDO,getHeight()/Fisica.ALTO_MUNDO);
    }

    private double[] aMundo(int px,int py){
        double s=escala();
        double ox=(getWidth()-Fisica.ANCHO_MUNDO*s)/2;
        double oy=(getHeight()-Fisica.ALTO_MUNDO*s)/2;
        return new double[]{(px-ox)/s,(py-oy)/s};
    }

    @Override
    protected void paintComponent(Graphics g0){
        Graphics2D g=(Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int w=getWidth();
        int h=getHeight();
        g.setClip(new RoundRectangle2D.Double(0,0,w,h,24,24));

        // fondo
        BufferedImage fondo=Recursos.imagen(juego!=null?juego.getNivel().getFondo():"fondoNivel.png");
        if(fondo!=null){
            Recursos.dibujarCubriendo(g,fondo,w,h);
        }else{
            g.setPaint(new GradientPaint(0,0,new Color(255,226,165),0,h,new Color(240,170,95)));
            g.fillRect(0,0,w,h);
        }

        if(juego!=null){
            // el mundo se ajusta al tamano del panel
            double s=escala();
            double ox=(w-Fisica.ANCHO_MUNDO*s)/2;
            double oy=(h-Fisica.ALTO_MUNDO*s)/2;
            Graphics2D gm=(Graphics2D) g.create();
            gm.translate(ox,oy);
            gm.scale(s,s);
            gm.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            juego.dibujar(gm);
            dibujarRastro(gm);
            gm.dispose();

            // estrellas recogidas (esquina superior izquierda)
            int total=juego.getEstrellasTotales();
            for(int i=0;i<total;i++){
                Estrella.dibujarEstrella(g,22+i*28,22,12,i<juego.getEstrellasRecogidas());
            }
        }
        g.dispose();
    }

    private void dibujarRastro(Graphics2D g){
        if(rastro.size()<2){
            return;
        }
        double[] anterior=null;
        int n=rastro.size();
        int i=0;
        for(double[] p:rastro){
            if(anterior!=null){
                float alfa=(float)(i+1)/n;
                g.setColor(new Color(1f,1f,1f,0.85f*alfa));
                g.setStroke(new BasicStroke(1.5f+3f*alfa,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(anterior[0],anterior[1],p[0],p[1]));
            }
            anterior=p;
            i++;
        }
    }
}
