package cut_the_rope_kjgm;

import java.io.*;
import java.util.Date;

public class GestorPartidas {

    public static final int MAX=3;
    public static Partida partidaActual;
    public static int nivelActual=0;

    //animar mapa
    public static int nivelRecienDesbloqueado = 0;

    //ruta
    private static File carpeta() {
        return new File(GestorUsuarios.CARPETA_DATOS + File.separator
                + GestorUsuarios.usuarioActual.nombreUsuario + File.separator + "partidas");
    }

    private static File archivo(int espacio) {
        return new File(carpeta(), "partida" + espacio + ".dat");
    }

    //cargar partida
    public static Partida cargar(int espacio) {
        File f = archivo(espacio);
        if (!f.exists()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (Partida) in.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    //las 3 partida de un usuario
    public static Partida[] cargarTodas() {
        Partida[] todas = new Partida[MAX];
        for (int i=0;i<MAX;i++) {
            todas[i]=cargar(i+1);
        }
        return todas;
    }

    public static int cantidad() {
        int n=0;
        for (Partida p : cargarTodas()) {
            if (p != null) n++;
        }
        return n;
    }

    //queda espacio?
    public static int espacioLibre() {
        for (int i = 1; i <= MAX; i++) {
            if (!archivo(i).exists()) return i;
        }
        return -1;
    }

    // guardar
    public static boolean guardar(Partida p) {
        try {
            carpeta().mkdirs();
            p.fecha = new Date();
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(archivo(p.espacio)))) {
                out.writeObject(p);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // guarda si se pasaron niveles
    public static boolean completarNivel(Partida p, int nivel, int puntaje, int estrellas) {
        boolean primeraVez=!p.completado(nivel);
        p.registrarResultado(nivel, puntaje, estrellas);
        if (primeraVez&&nivel<Partida.NIVELES) {
            nivelRecienDesbloqueado=nivel+1;
        }
        return guardar(p);
    }

    public static Partida crearNueva(int espacio) {
        Partida p=new Partida();
        p.espacio=espacio;
        if (!guardar(p)) return null;
        return p;
    }

    //borrar partida
    public static boolean eliminar(int espacio) {
        File f = archivo(espacio);
        if (!f.exists()) return false;
        borrarRecursivo(f);
        return !f.exists();
    }

    //borra con recursividad las carpetas empezando por lo hijos
    public static void borrarRecursivo(File f) {
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) {
                for (File hijo : hijos) {
                    borrarRecursivo(hijo);//
                }
            }
        }
        f.delete();
    }
}
