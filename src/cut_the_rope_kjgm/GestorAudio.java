/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

import java.awt.Component;
import java.awt.Container;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.SourceDataLine;
import javax.swing.AbstractButton;

// musica y efectos de sonido en uno hilo cada uno
public class GestorAudio {

    private static volatile String musicaPedida=null;  
    private static volatile boolean corriendo=false;
    private static volatile boolean pausada=false;
    private static volatile double volMusica=0.7;      
    private static volatile double volEfectos=0.7;
    private static volatile boolean silenciado=false;
    private static volatile boolean musicaActiva=true;

    //cola efectos de sonido, 
    private static final BlockingQueue<String> colaEfectos=new LinkedBlockingQueue<>();
    
    private static Thread hiloMusica;
    private static Thread hiloEfectos;

    private static final double PASO_FADE=0.03;   //de cuanto en cuanto baja?

    
    
    
    public static synchronized void iniciar() {
        if(corriendo){
            return;
        }
        corriendo=true;
        hiloMusica=new Thread(()->bucleMusica(), "Hilo-Musica");
        hiloEfectos=new Thread(()->bucleEfectos(), "Hilo-Efectos");
        hiloMusica.setDaemon(true);
        hiloEfectos.setDaemon(true);
        hiloMusica.start();
        hiloEfectos.start();
    }

    public static synchronized void cerrar() {
        corriendo=false;
        musicaPedida=null;
        colaEfectos.clear();
        try {
            if (hiloMusica!=null) {
                hiloMusica.interrupt();
                hiloMusica.join(1500);
            }
            if (hiloEfectos!=null) {
                hiloEfectos.interrupt();
                hiloEfectos.join(1500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        hiloMusica=null;
        hiloEfectos=null;
    }

    public static void aplicarPreferencias(Usuario u) {
        volMusica=u.volumenMusica/100.0;
        volEfectos=u.volumenEfectos/100.0;
        silenciado=u.silenciado;
        musicaActiva=!u.musicaDesactivada;
    }

    //musica
    public static String pista(int numero) {
        return "/audio/musica"+numero+".wav";
    }

    public static String pistaNivel(int nivel) {
        return "/audio/nivel"+nivel+".wav";
    }

    public static void reproducirMusica(String recurso) {
        iniciar();
        musicaPedida=recurso; //para que la musica no cambie de un solo
    }

    public static void musicaMenu() {
        reproducirMusica(pista(GestorUsuarios.usuarioActual.pistaMenuElegida()));
    }

    public static void musicaMapa() {
        reproducirMusica(pista(GestorUsuarios.usuarioActual.pistaMapaElegida()));
    }

    public static void detenerMusica() {
        musicaPedida = null;
    }

    public static void pausar() {
        pausada = true;
    }

    public static void reanudar() {
        pausada = false;
    }

    //efectos de sonido
    public static void efecto(String nombre) {
        if (!corriendo||silenciado||volEfectos<=0) {
            return;
        }
        if (colaEfectos.size()<8) {//maximo
            colaEfectos.offer(nombre);
        }
    }

    // recursivo toda la ventana botones con sonido añado
    public static void conectarClics(Container contenedor) {
        for (Component c : contenedor.getComponents()) {
            if (c instanceof AbstractButton) {
                AbstractButton b = (AbstractButton) c;
                if (b.getClientProperty("clicConectado")==null) {
                    b.putClientProperty("clicConectado", Boolean.TRUE);
                    b.addActionListener(e -> efecto("clic"));
                }
            }
            if (c instanceof Container) {
                conectarClics((Container) c);
            }
        }
    }

    //hilo music
    private static void bucleMusica() {
        String actual=null;
        AudioInputStream flujo=null;
        SourceDataLine linea=null;
        byte[] buffer=new byte[4096];
        double ganancia=0;
        try {
            while (corriendo) {
                try {
                    String pedida =musicaPedida;
                    boolean cambiando=!Objects.equals(pedida, actual);

                    double objetivo=0;
                    if (!cambiando&&pedida!=null&&!silenciado&&musicaActiva) {
                        objetivo=volMusica;
                    }
                    if (ganancia<objetivo) {
                        ganancia=Math.min(objetivo, ganancia+PASO_FADE);
                    } else if (ganancia>objetivo){
                        ganancia=Math.max(objetivo,ganancia-PASO_FADE);
                    }

                    //crossfade
                    if (cambiando&&ganancia<=0.0001) {
                        cerrarLinea(linea, flujo);
                        linea=null;
                        flujo=null;
                        actual=pedida;
                        if (pedida!=null) {
                            flujo=abrirFlujo(pedida);
                            if (flujo!=null) {
                                linea=abrirLinea(flujo.getFormat());
                                if (linea==null) {
                                    flujo.close();
                                    flujo=null;
                                }
                            }
                        }
                        continue;
                    }

                    //
                    if (flujo==null||linea==null||pausada||ganancia<=0.0001) {
                        Thread.sleep(30);
                        continue;
                    }

                    int n=flujo.read(buffer, 0, buffer.length);
                    if (n<0){ //reactivar la rocola
                        flujo.close();
                        flujo=abrirFlujo(actual);
                        if (flujo==null) {
                            Thread.sleep(200);
                        }
                        continue;
                    }
                    aplicarGanancia(buffer, n, ganancia);
                    linea.write(buffer, 0, n);

                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.out.println("error de sonido: "+e.getMessage());
                    cerrarLinea(linea, flujo);
                    linea=null;
                    flujo=null;
                    actual=musicaPedida;
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException ie) {
                        break;
                    }
                }
            }
        } finally {
            cerrarLinea(linea, flujo);
        }
    }

    //abro el archivo formato wav para convertirlo
    static AudioInputStream abrirFlujo(String recurso) {
        try {
            URL url=GestorAudio.class.getResource(recurso);
            if (url==null) {
                System.out.println("No se encontro el audio: "+recurso);
                return null;
            }
            AudioInputStream original=AudioSystem.getAudioInputStream(url);
            AudioFormat f=original.getFormat();
            AudioFormat pcm=new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, f.getSampleRate(),16, f.getChannels(), f.getChannels() * 2, f.getSampleRate(), false);
            if (AudioSystem.isConversionSupported(pcm, f)) {
                return AudioSystem.getAudioInputStream(pcm, original);
            }
            System.out.println("Formato no soportado (usa WAV PCM de 16 bits): "+recurso);
            original.close();
            return null;
        } catch (Exception e) {
            System.out.println("No se pudo abrir "+recurso+": "+e.getMessage());
            return null;
        }
    }

    private static SourceDataLine abrirLinea(AudioFormat formato) {
        try {
            SourceDataLine linea=AudioSystem.getSourceDataLine(formato);
            linea.open(formato, 16384);
            linea.start();
            return linea;
        } catch (Exception e) {
            System.out.println("No hay salida de audio: "+e.getMessage());
            return null;
        }
    }

    private static void cerrarLinea(SourceDataLine linea, AudioInputStream flujo) {
        try {
            if (linea!=null) {
                linea.stop();
                linea.close();
            }
            if (flujo!=null) {
                flujo.close();
            }
        } catch (Exception e) {
            //nothing ever happens
        }
    }

    static void aplicarGanancia(byte[] buf, int n, double ganancia) {
        for (int i=0;i+1<n;i+=2) {
            int muestra=(short)((buf[i+1]<< 8)|(buf[i]&0xFF));
            muestra=(int)(muestra*ganancia);
            buf[i]=(byte) muestra;
            buf[i+1]=(byte)(muestra>>8);
        }
    }

    //hilo efectos
    private static void bucleEfectos() {
        while (corriendo) {
            try {
                String nombre=colaEfectos.take(); //esperar a que alguien haga fila
                if (!silenciado&&volEfectos>0) {
                    reproducirEfecto(nombre);
                }
            } catch (InterruptedException e) {
                return;
            } catch (Exception e) {
                System.out.println("Error en efecto: "+e.getMessage());
            }
        }
    }

    private static void reproducirEfecto(String nombre) throws Exception {
        URL url=GestorAudio.class.getResource("/audio/"+nombre+".wav");
        if (url==null) {
            System.out.println("No se encontro el efecto: "+nombre);
            return;
        }
        try (AudioInputStream in=AudioSystem.getAudioInputStream(url)) {
            Clip clip=AudioSystem.getClip();
            clip.open(in);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain=(FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float db=(float)(20.0*Math.log10(Math.max(volEfectos, 0.0001)));
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
            }
            CountDownLatch fin=new CountDownLatch(1);
            clip.addLineListener(ev -> {
                if (ev.getType() == LineEvent.Type.STOP) {
                    fin.countDown();
                }
            });
            clip.start();
            //sonidos orden
            fin.await(clip.getMicrosecondLength() / 1000 + 500, TimeUnit.MILLISECONDS);
            clip.close();
        }
    }
}
