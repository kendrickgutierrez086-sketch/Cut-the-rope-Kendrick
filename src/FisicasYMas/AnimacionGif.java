/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import org.w3c.dom.Node;

/**
 *
 * @author kendr
 */
// Lee un gif animado cuadro por cuadro y lo reproduce una sola vez, desde el momento en que se pide.
// Asi sabemos cuanto dura y podemos esperar a que termine.
public class AnimacionGif{

    private final BufferedImage[] cuadros;
    private final int[] retrasos; // milisegundos de cada cuadro
    private final int totalMs;
    private long inicio=0;
    private boolean iniciada=false;

    private AnimacionGif(BufferedImage[] cuadros,int[] retrasos){
        this.cuadros=cuadros;
        this.retrasos=retrasos;
        int suma=0;
        for(int r:retrasos){
            suma+=r;
        }
        totalMs=suma;
    }

    public AnimacionGif copia(){
        return new AnimacionGif(cuadros,retrasos);
    }

    public int getTotalMs(){
        return totalMs;
    }

    public int getCantidadCuadros(){
        return cuadros.length;
    }

    public void iniciar(){
        inicio=System.currentTimeMillis();
        iniciada=true;
    }

    public boolean terminada(){
        return iniciada&&System.currentTimeMillis()-inicio>=totalMs;
    }

    // El cuadro que toca mostrar ahora. Al terminar se queda en el ultimo.
    public BufferedImage cuadroActual(){
        if(!iniciada){
            return cuadros[0];
        }
        long t=System.currentTimeMillis()-inicio;
        long acumulado=0;
        for(int i=0;i<cuadros.length;i++){
            acumulado+=retrasos[i];
            if(t<acumulado){
                return cuadros[i];
            }
        }
        return cuadros[cuadros.length-1];
    }

    // Copia de la animacion con todos los cuadros reducidos para que quepan en la caja
    public AnimacionGif ajustada(int maxAncho,int maxAlto){
        // se recorta lo transparente usando el mismo recuadro en todos los cuadros (para que no se muevan)
        int minX=Integer.MAX_VALUE;
        int minY=Integer.MAX_VALUE;
        int maxX=-1;
        int maxY=-1;
        for(BufferedImage c:cuadros){
            for(int y=0;y<c.getHeight();y++){
                for(int x=0;x<c.getWidth();x++){
                    if((c.getRGB(x,y)>>>24)>24){
                        minX=Math.min(minX,x);
                        maxX=Math.max(maxX,x);
                        minY=Math.min(minY,y);
                        maxY=Math.max(maxY,y);
                    }
                }
            }
        }
        BufferedImage[] base=cuadros;
        if(maxX>=0){
            base=new BufferedImage[cuadros.length];
            for(int i=0;i<cuadros.length;i++){
                base[i]=cuadros[i].getSubimage(minX,minY,maxX-minX+1,maxY-minY+1);
            }
        }
        BufferedImage primero=base[0];
        double escala=Math.min((double) maxAncho/primero.getWidth(),(double) maxAlto/primero.getHeight());
        int w=Math.max(1,(int) Math.round(primero.getWidth()*escala));
        int h=Math.max(1,(int) Math.round(primero.getHeight()*escala));
        BufferedImage[] nuevos=new BufferedImage[cuadros.length];
        for(int i=0;i<cuadros.length;i++){
            nuevos[i]=Recursos.escalar(base[i],w,h);
        }
        return new AnimacionGif(nuevos,retrasos);
    }

    // ---------- Lectura del archivo ----------
    private static Node buscarNodo(Node raiz,String nombre){
        for(Node n=raiz.getFirstChild();n!=null;n=n.getNextSibling()){
            if(n.getNodeName().equals(nombre)){
                return n;
            }
        }
        return null;
    }

    private static int numero(Node nodo,String atributo,int porDefecto){
        if(nodo==null||nodo.getAttributes().getNamedItem(atributo)==null){
            return porDefecto;
        }
        return Integer.parseInt(nodo.getAttributes().getNamedItem(atributo).getNodeValue());
    }

    private static BufferedImage copiar(BufferedImage img){
        BufferedImage c=new BufferedImage(img.getWidth(),img.getHeight(),BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=c.createGraphics();
        g.drawImage(img,0,0,null);
        g.dispose();
        return c;
    }

    // Devuelve la animacion o null si no se pudo leer
    public static AnimacionGif cargar(URL url){
        try(ImageInputStream entrada=ImageIO.createImageInputStream(url.openStream())){
            Iterator<ImageReader> lectores=ImageIO.getImageReadersByFormatName("gif");
            ImageReader lector=lectores.next();
            lector.setInput(entrada,false);
            int n=lector.getNumImages(true);

            // tamano total del gif
            int ancho=0;
            int alto=0;
            IIOMetadata flujo=lector.getStreamMetadata();
            if(flujo!=null){
                Node raiz=flujo.getAsTree("javax_imageio_gif_stream_1.0");
                Node pantalla=buscarNodo(raiz,"LogicalScreenDescriptor");
                ancho=numero(pantalla,"logicalScreenWidth",0);
                alto=numero(pantalla,"logicalScreenHeight",0);
            }
            if(ancho<=0||alto<=0){
                BufferedImage primero=lector.read(0);
                ancho=primero.getWidth();
                alto=primero.getHeight();
            }

            BufferedImage lienzo=new BufferedImage(ancho,alto,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=lienzo.createGraphics();
            List<BufferedImage> lista=new ArrayList<>();
            int[] retrasos=new int[n];
            for(int i=0;i<n;i++){
                BufferedImage cuadro=lector.read(i);
                Node raiz=lector.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
                Node descriptor=buscarNodo(raiz,"ImageDescriptor");
                Node control=buscarNodo(raiz,"GraphicControlExtension");
                int izq=numero(descriptor,"imageLeftPosition",0);
                int arr=numero(descriptor,"imageTopPosition",0);
                int w=numero(descriptor,"imageWidth",cuadro.getWidth());
                int h=numero(descriptor,"imageHeight",cuadro.getHeight());
                int retraso=numero(control,"delayTime",10)*10;
                retrasos[i]=retraso<=10?100:retraso;
                String descarte="none";
                if(control!=null&&control.getAttributes().getNamedItem("disposalMethod")!=null){
                    descarte=control.getAttributes().getNamedItem("disposalMethod").getNodeValue();
                }
                BufferedImage previo=descarte.equals("restoreToPrevious")?copiar(lienzo):null;
                g.drawImage(cuadro,izq,arr,null);
                lista.add(copiar(lienzo));
                // lo que pide el gif que se haga antes del siguiente cuadro
                if(descarte.equals("restoreToBackgroundColor")){
                    g.setComposite(AlphaComposite.Clear);
                    g.fillRect(izq,arr,w,h);
                    g.setComposite(AlphaComposite.SrcOver);
                }else if(previo!=null){
                    g.setComposite(AlphaComposite.Clear);
                    g.fillRect(0,0,ancho,alto);
                    g.setComposite(AlphaComposite.SrcOver);
                    g.drawImage(previo,0,0,null);
                }
            }
            g.dispose();
            lector.dispose();
            if(lista.isEmpty()){
                return null;
            }
            return new AnimacionGif(lista.toArray(new BufferedImage[0]),retrasos);
        }catch(Exception e){
            System.out.println("No se pudo leer el gif: "+e.getMessage());
            return null;
        }
    }
}
