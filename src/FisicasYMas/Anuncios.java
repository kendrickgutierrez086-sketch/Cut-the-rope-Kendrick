package FIsicasYMas;

import cut_the_rope_kjgm.GestorUsuarios;
import cut_the_rope_kjgm.Textos;
import cut_the_rope_kjgm.Usuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 *
 * @author kendr
 */
// Ventana de anuncios. Despues de completar un nivel se abre aparte de la ventana del juego
// y muestra una de las imagenes /imagenes/anuncio1.png ... anuncio6.png (elegida al azar).
// Se queda abierta hasta que el jugador la cierre. Se puede apagar desde Configuracion
// (Usuario.anunciosDesactivados).
public class Anuncios extends JFrame{

    private static final int TOTAL=6;
    private static final Random AZAR=new Random();
    private static int ultimo=0; // el ultimo anuncio mostrado, para no repetirlo seguido
    private static Anuncios abierto=null; // solo hay una ventana de anuncio a la vez

    // Llamar cada vez que se completa un nivel. Si el jugador apago los anuncios no hace nada.
    // Nunca lanza errores: si falta la imagen, el juego sigue normal.
    public static void mostrarSiCorresponde(){
        try{
            Usuario u=GestorUsuarios.usuarioActual;
            if(u!=null&&u.anunciosDesactivados){
                return;
            }
            SwingUtilities.invokeLater(()->{
                try{
                    BufferedImage img=elegirAnuncio();
                    if(img==null){
                        return; // no hay ninguna imagen anuncioN.png
                    }
                    if(abierto!=null){
                        abierto.cerrar();
                    }
                    Anuncios a=new Anuncios(img);
                    abierto=a;
                    a.setVisible(true);
                }catch(Throwable e){
                    System.err.println("No se pudo mostrar el anuncio: "+e);
                    abierto=null;
                }
            });
        }catch(Throwable e){
            System.err.println("No se pudo mostrar el anuncio: "+e);
        }
    }

    // Elige al azar entre los anuncios que existen, distinto al anterior si se puede
    private static BufferedImage elegirAnuncio(){
        List<Integer> disponibles=new ArrayList<>();
        for(int n=1;n<=TOTAL;n++){
            if(Anuncios.class.getResource("/imagenes/anuncio"+n+".png")!=null){
                disponibles.add(n);
            }
        }
        if(disponibles.isEmpty()){
            System.err.println("No hay imagenes anuncio1.png ... anuncio"+TOTAL+".png en la carpeta imagenes");
            return null;
        }
        if(disponibles.size()>1){
            disponibles.remove(Integer.valueOf(ultimo));
        }
        int n=disponibles.get(AZAR.nextInt(disponibles.size()));
        try{
            BufferedImage img=ImageIO.read(Anuncios.class.getResource("/imagenes/anuncio"+n+".png"));
            if(img!=null){
                ultimo=n;
            }
            return img;
        }catch(java.io.IOException e){
            System.err.println("No se pudo leer anuncio"+n+".png: "+e);
            return null;
        }
    }

    private Anuncios(BufferedImage imagen){
        setTitle(Textos.t("Anuncio"));
        setSize(360,640); // mismo tamano que las demas ventanas
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        URL icono=Anuncios.class.getResource("/imagenes/icono.png");
        if(icono!=null){
            Image img=new ImageIcon(icono).getImage();
            setIconImage(img);
        }
        getContentPane().setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        add(new PanelImagen(imagen),BorderLayout.CENTER);
        JButton btnCerrar=new JButton(Textos.t("Cerrar anuncio"));
        btnCerrar.addActionListener(e->cerrar());
        add(btnCerrar,BorderLayout.SOUTH);
        addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e){
                cerrar();
            }
        });
    }

    private void cerrar(){
        if(abierto==this){
            abierto=null;
        }
        dispose();
    }

    // Panel negro que dibuja la imagen centrada y ajustada al espacio, sin deformarla
    private static class PanelImagen extends JPanel{

        private final BufferedImage imagen;

        PanelImagen(BufferedImage imagen){
            this.imagen=imagen;
            setBackground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            double escala=Math.min((double) getWidth()/imagen.getWidth(),(double) getHeight()/imagen.getHeight());
            int w=(int) Math.round(imagen.getWidth()*escala);
            int h=(int) Math.round(imagen.getHeight()*escala);
            Graphics2D g2=(Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(imagen,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);
            g2.dispose();
        }
    }
}
