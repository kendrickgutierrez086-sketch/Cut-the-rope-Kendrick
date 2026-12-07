package FIsicasYMas;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 *
 * @author kendr
 */
// Burbuja (Burbuja.png). Si el dulce la toca queda dentro y sube flotando.
// Hay que tocarla con el mouse para reventarla y que el dulce vuelva a caer.
public class Burbuja extends ElementoJuego{

    private static final double EMPUJE=1.5*Fisica.GRAVEDAD; // anula la gravedad y empuja hacia arriba
    private static final double TIEMPO_REVENTAR=0.25;

    private final double radio=36;
    private final double yBase;
    private boolean atrapado=false; // el dulce esta dentro
    private boolean reventada=false;
    private double fase=0;
    private double tiempoReventar=0;

    public Burbuja(double x,double y){
        super(x,y);
        yBase=y;
    }

    public double getRadio(){
        return radio;
    }

    public boolean isAtrapado(){
        return atrapado;
    }

    public boolean isReventada(){
        return reventada;
    }

    // true si el dulce entro en la burbuja
    public boolean tocaA(Caramelo c){
        return !atrapado&&!reventada&&Math.hypot(c.getX()-x,c.getY()-y)<radio-4;
    }

    public void atrapar(){
        atrapado=true;
    }

    // El clic revienta la burbuja solo si tiene al dulce dentro. Devuelve true si se revento.
    public boolean pinchar(double px,double py){
        if(atrapado&&Math.hypot(px-x,py-y)<=radio+12){
            atrapado=false;
            reventada=true;
            return true;
        }
        return false;
    }

    // Mientras tiene al dulce, lo hace subir despacio (la llama el juego con el candado puesto)
    public void aplicarA(Caramelo c,double dt){
        if(!atrapado){
            return;
        }
        Particula p=c.getParticula();
        p.y-=EMPUJE*dt*dt;
        // frena el dulce para que suba con calma
        double vx=(p.x-p.px)*0.94;
        double vy=(p.y-p.py)*0.94;
        p.px=p.x-vx;
        p.py=p.y-vy;
        // la burbuja se queda en el techo
        double techo=radio+4;
        if(p.y<techo){
            p.y=techo;
            p.py=p.y;
        }
        x=p.x;
        y=p.y;
    }

    @Override
    public void actualizar(double dt){
        fase+=dt*3;
        if(reventada){
            tiempoReventar+=dt;
        }else if(!atrapado){
            y=yBase+3*Math.sin(fase); // flota suavemente
        }
    }

    @Override
    public void dibujar(Graphics2D g){
        double r=radio;
        float alfa=1f;
        if(reventada){
            if(tiempoReventar>TIEMPO_REVENTAR){
                return;
            }
            double t=tiempoReventar/TIEMPO_REVENTAR;
            r=radio*(1+0.5*t); // se agranda y se desvanece
            alfa=(float)(1-t);
        }else if(atrapado){
            r=radio+3;
        }
        int tam=(int) Math.round(r*2);
        BufferedImage img=Recursos.ajustada("Burbuja.png",tam,tam);
        Composite anterior=g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alfa));
        if(img!=null){
            g.drawImage(img,(int) Math.round(x-img.getWidth()/2.0),(int) Math.round(y-img.getHeight()/2.0),null);
        }else{
            g.setColor(new Color(170,215,255,110));
            g.fill(new Ellipse2D.Double(x-r,y-r,r*2,r*2));
            g.setColor(new Color(255,255,255,200));
            g.draw(new Ellipse2D.Double(x-r,y-r,r*2,r*2));
        }
        g.setComposite(anterior);
    }
}
