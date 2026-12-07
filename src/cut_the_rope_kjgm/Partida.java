package cut_the_rope_kjgm;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int NIVELES = 5;

    public int espacio;                 //espacio partida del 1 al 3
    public Date fecha=new Date();     //fecha guardado
    public int nivelAlcanzado=1;      //en que nivel se quedo
    public int puntaje=0;             //mejor puntaje de cada nivel
    public int vidas=3;
    public long tiempoSegundos=0;

    //esta pasado cada nivel?
    public boolean[] desbloqueados = {true, false, false, false, false};
    public int[] estrellas=new int[5];//

    // Se crean al usarse,las partidas guardadas antes sigan funcionando
    public boolean[] completados;
    public int[] puntajesNivel;

    private void asegurar() {
        if (desbloqueados==null || desbloqueados.length < NIVELES) {
            desbloqueados =new boolean[]{true, false, false, false, false};
        }
        if (estrellas==null || estrellas.length < NIVELES) {
            estrellas=new int[NIVELES];
        }
        if (completados==null||completados.length < NIVELES) {
            completados=new boolean[NIVELES];
        }
        if (puntajesNivel == null || puntajesNivel.length < NIVELES) {
            puntajesNivel = new int[NIVELES];
        }
    }

    // Los niveles se numeran de 1 a 5
    public boolean completado(int nivel) {
        asegurar();
        return completados[nivel - 1];
    }

    public boolean desbloqueado(int nivel) {
        asegurar();
        return desbloqueados[nivel - 1];
    }

    public int estrellasDe(int nivel) {
        asegurar();
        return estrellas[nivel - 1];
    }

    public int puntajeDe(int nivel) {
        asegurar();
        return puntajesNivel[nivel - 1];
    }

    public boolean juegoCompletado() {
        return completado(NIVELES);
    }

    // Guarda el resultado de un nivel: se queda con el mejor puntaje y desbloquea el siguiente
    public void registrarResultado(int nivel, int puntajeObtenido, int estrellasObtenidas) {
        asegurar();
        int i = nivel - 1;
        completados[i] = true;
        puntajesNivel[i] = Math.max(puntajesNivel[i], puntajeObtenido);
        estrellas[i] = Math.max(estrellas[i], estrellasObtenidas);
        if (nivel < NIVELES) {
            desbloqueados[nivel] = true;                      // el siguiente nivel
            nivelAlcanzado = Math.max(nivelAlcanzado, nivel + 1);
        } else {
            nivelAlcanzado = NIVELES;
        }
        puntaje = 0;
        for (int p : puntajesNivel) {
            puntaje += p;
        }
    }

    public String fechaTexto() {
        return new SimpleDateFormat("dd/MM/yyyy").format(fecha);
    }

    public String tiempoTexto() {
        long min = tiempoSegundos / 60;
        long seg = tiempoSegundos % 60;
        return String.format("%02d:%02d", min, seg);
    }
}
