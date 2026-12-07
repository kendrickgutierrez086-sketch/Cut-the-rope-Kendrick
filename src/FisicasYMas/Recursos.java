/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import javax.imageio.ImageIO;

/**
 *
 * @author kendr
 */
// Carga las imagenes de la carpeta imagenes una sola vez
public class Recursos{

    private static final HashMap<String,BufferedImage> cache=new HashMap<>();
    private static final HashMap<String,BufferedImage> cacheAjustadas=new HashMap<>();
    private static final HashMap<String,AnimacionGif> cacheGif=new HashMap<>();

    // Busca el recurso con el nombre exacto y, si no esta, con todo en minusculas o con la primera en mayuscula
    private static URL buscar(String nombre){
        String[] intentos={nombre,nombre.toLowerCase(),
            Character.toUpperCase(nombre.charAt(0))+nombre.substring(1).toLowerCase()};
        for(String n:intentos){
            URL url=Recursos.class.getResource("/imagenes/"+n);
            if(url!=null){
                return url;
            }
        }
        return null;
    }

    // Devuelve la imagen o null si no existe
    public static synchronized BufferedImage imagen(String nombre){
        if(cache.containsKey(nombre)){
            return cache.get(nombre);
        }
        BufferedImage img=null;
        try{
            URL url=buscar(nombre);
            if(url!=null){
                img=ImageIO.read(url);
            }else{
                System.out.println("No se encontro la imagen: "+nombre);
            }
        }catch(IOException e){
            System.out.println("No se pudo leer la imagen: "+nombre);
        }
        cache.put(nombre,img);
        return img;
    }

    // Devuelve la primera imagen que exista entre los nombres dados (o null si no hay ninguna)
    public static BufferedImage imagenPrimera(String...nombres){
        for(String n:nombres){
            if(buscar(n)!=null){
                return imagen(n);
            }
        }
        System.out.println("No se encontro ninguna de estas imagenes: "+String.join(", ",nombres));
        return null;
    }

    // Quita los bordes transparentes de una imagen (asi el dibujo queda pegado a su borde real)
    public static BufferedImage recortarTransparente(BufferedImage img){
        int w=img.getWidth();
        int h=img.getHeight();
        int minX=w;
        int minY=h;
        int maxX=-1;
        int maxY=-1;
        for(int y=0;y<h;y++){
            for(int x=0;x<w;x++){
                if((img.getRGB(x,y)>>>24)>24){
                    minX=Math.min(minX,x);
                    maxX=Math.max(maxX,x);
                    minY=Math.min(minY,y);
                    maxY=Math.max(maxY,y);
                }
            }
        }
        if(maxX<0||(minX==0&&minY==0&&maxX==w-1&&maxY==h-1)){
            return img;
        }
        return img.getSubimage(minX,minY,maxX-minX+1,maxY-minY+1);
    }

    // Busca la fila donde empieza la superficie clara de una plataforma: la primera fila en la que
    // mas de un tercio del ancho es un color claro y no transparente (la sombra oscura no cuenta).
    // Devuelve -1 si no la encuentra.
    public static int filaSuperficie(BufferedImage img){
        int w=img.getWidth();
        int h=img.getHeight();
        for(int y=0;y<h;y++){
            int claros=0;
            for(int x=0;x<w;x++){
                int argb=img.getRGB(x,y);
                int alfa=argb>>>24;
                int brillo=(((argb>>16)&255)+((argb>>8)&255)+(argb&255))/3;
                if(alfa>200&&brillo>110){
                    claros++;
                }
            }
            if(claros>=w*0.35){
                return y;
            }
        }
        return -1;
    }

    // Imagen reducida para que quepa en la caja (sin deformarla). Se guarda para no repetir el trabajo.
    // Antes de reducirla se le quitan los bordes transparentes.
    public static synchronized BufferedImage ajustada(String nombre,int maxAncho,int maxAlto){
        String clave=nombre+"@"+maxAncho+"x"+maxAlto;
        if(cacheAjustadas.containsKey(clave)){
            return cacheAjustadas.get(clave);
        }
        BufferedImage original=imagen(nombre);
        BufferedImage resultado=null;
        if(original!=null){
            original=recortarTransparente(original);
            double escala=Math.min((double) maxAncho/original.getWidth(),(double) maxAlto/original.getHeight());
            int w=Math.max(1,(int) Math.round(original.getWidth()*escala));
            int h=Math.max(1,(int) Math.round(original.getHeight()*escala));
            resultado=escalar(original,w,h);
        }
        cacheAjustadas.put(clave,resultado);
        return resultado;
    }

    // Reduce una imagen por pasos (mitad, mitad...) para que se vea suave
    public static BufferedImage escalar(BufferedImage origen,int w,int h){
        BufferedImage actual=origen;
        int cw=actual.getWidth();
        int ch=actual.getHeight();
        while(cw/2>=w&&ch/2>=h){
            cw/=2;
            ch/=2;
            actual=paso(actual,cw,ch);
        }
        if(cw!=w||ch!=h||actual==origen){
            actual=paso(actual,w,h);
        }
        return actual;
    }

    private static BufferedImage paso(BufferedImage origen,int w,int h){
        BufferedImage destino=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(origen,0,0,w,h,null);
        g.dispose();
        return destino;
    }

    // Devuelve una animacion lista para reproducirse desde el principio (o null si no existe el gif)
    public static synchronized AnimacionGif gif(String nombre){
        if(!cacheGif.containsKey(nombre)){
            URL url=buscar(nombre);
            AnimacionGif base=null;
            if(url!=null){
                base=AnimacionGif.cargar(url);
            }else{
                System.out.println("No se encontro el gif: "+nombre);
            }
            cacheGif.put(nombre,base);
        }
        AnimacionGif base=cacheGif.get(nombre);
        return base==null?null:base.copia();
    }

    // Dibuja la imagen cubriendo todo el espacio (se recorta lo que sobre, sin deformarla)
    public static void dibujarCubriendo(Graphics2D g,BufferedImage img,int ancho,int alto){
        double escala=Math.max((double) ancho/img.getWidth(),(double) alto/img.getHeight());
        int w=(int) Math.ceil(img.getWidth()*escala);
        int h=(int) Math.ceil(img.getHeight()*escala);
        g.drawImage(img,(ancho-w)/2,(alto-h)/2,w,h,null);
    }
}
