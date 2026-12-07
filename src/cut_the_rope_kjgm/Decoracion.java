package cut_the_rope_kjgm;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;

/**
 *
 * @author kendr
 */
// Fondo y titulo de las pantallas que no son de juego.
// - /imagenes/Fondom.png se dibuja detras de todas las pantallas (la clase Pantalla lo instala).
// - /imagenes/titulo.png reemplaza al texto grande "Cut the Rope" de la pantalla de inicio de sesion.
// Si alguna imagen no existe, la pantalla se ve como antes.
public class Decoracion {

    private static final BufferedImage FONDO=cargar("Fondom.png");
    private static final BufferedImage TITULO=cargar("titulo.png");

    private static BufferedImage cargar(String nombre){
        try{
            URL url=Decoracion.class.getResource("/imagenes/"+nombre);
            return url==null?null:ImageIO.read(url);
        }catch(java.io.IOException e){
            return null;
        }
    }

    // Panel que se usa como contenido de la ventana: dibuja el fondo (y el titulo si hay)
    public static JPanel crearPanelFondo(){
        return new PanelFondo();
    }

    // Se llama desde Pantalla.mostrar(). Deja los controles transparentes sobre el fondo
    // y cambia el texto "Cut the Rope" por la imagen del titulo.
    public static void aplicar(Container contenido){
        if(!(contenido instanceof PanelFondo)){
            return;
        }
        transparentar(contenido);
        if(TITULO!=null){
            JLabel lbl=buscarTitulo(contenido);
            if(lbl!=null){
                lbl.setText("");
                ((PanelFondo) contenido).titulo=TITULO;
            }
        }
    }

    // casillas y barras de volumen son grises por defecto: se hacen transparentes
    private static void transparentar(Container c){
        for(Component hijo:c.getComponents()){
            if(hijo instanceof JCheckBox||hijo instanceof JRadioButton||hijo instanceof JSlider){
                ((javax.swing.JComponent) hijo).setOpaque(false);
            }
            if(hijo instanceof Container){
                transparentar((Container) hijo);
            }
        }
    }

    private static JLabel buscarTitulo(Container c){
        for(Component hijo:c.getComponents()){
            if(hijo instanceof JLabel&&"Cut the Rope".equalsIgnoreCase(((JLabel) hijo).getText())){
                return (JLabel) hijo;
            }
            if(hijo instanceof Container){
                JLabel l=buscarTitulo((Container) hijo);
                if(l!=null){
                    return l;
                }
            }
        }
        return null;
    }

    private static class PanelFondo extends JPanel{

        BufferedImage titulo=null;

        PanelFondo(){
            super(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            if(FONDO==null){
                return;
            }
            Graphics2D g2=(Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int w=getWidth();
            int h=getHeight();
            // el fondo cubre toda la ventana (sin deformarse, recortando lo que sobre)
            double e=Math.max((double) w/FONDO.getWidth(),(double) h/FONDO.getHeight());
            int fw=(int) Math.round(FONDO.getWidth()*e);
            int fh=(int) Math.round(FONDO.getHeight()*e);
            g2.drawImage(FONDO,(w-fw)/2,(h-fh)/2,fw,fh,null);
            if(titulo!=null){
                // el titulo va arriba, centrado, en el espacio que queda sobre los campos (de y=10 a y=130)
                int cajaW=w-30;
                int cajaH=120;
                double t=Math.min((double) cajaW/titulo.getWidth(),(double) cajaH/titulo.getHeight());
                int tw=(int) Math.round(titulo.getWidth()*t);
                int th=(int) Math.round(titulo.getHeight()*t);
                g2.drawImage(titulo,(w-tw)/2,10+(cajaH-th)/2,tw,th,null);
            }
            g2.dispose();
        }
    }
}
