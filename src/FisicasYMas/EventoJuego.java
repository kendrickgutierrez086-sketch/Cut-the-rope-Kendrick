/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Algo que paso en el juego. Se guarda en la COLA de eventos y lo procesa el hilo de logica.
public class EventoJuego{

    public enum Tipo{
        CORTE,ESTRELLA,CAIDA,COMIDO,BURBUJA,PINCHAR,PICO
    }

    public final Tipo tipo;
    public final double x1;
    public final double y1;
    public final double x2;
    public final double y2;
    public final int indice;

    private EventoJuego(Tipo tipo,double x1,double y1,double x2,double y2,int indice){
        this.tipo=tipo;
        this.x1=x1;
        this.y1=y1;
        this.x2=x2;
        this.y2=y2;
        this.indice=indice;
    }

    public static EventoJuego corte(double x1,double y1,double x2,double y2){
        return new EventoJuego(Tipo.CORTE,x1,y1,x2,y2,-1);
    }

    public static EventoJuego estrella(int indice){
        return new EventoJuego(Tipo.ESTRELLA,0,0,0,0,indice);
    }

    public static EventoJuego caida(){
        return new EventoJuego(Tipo.CAIDA,0,0,0,0,-1);
    }

    public static EventoJuego comido(){
        return new EventoJuego(Tipo.COMIDO,0,0,0,0,-1);
    }

    // el dulce entro en una burbuja
    public static EventoJuego burbuja(){
        return new EventoJuego(Tipo.BURBUJA,0,0,0,0,-1);
    }

    // clic del jugador en (x, y): sirve para reventar burbujas
    public static EventoJuego pinchar(double x,double y){
        return new EventoJuego(Tipo.PINCHAR,x,y,x,y,-1);
    }

    // el dulce toco unos picos
    public static EventoJuego pico(){
        return new EventoJuego(Tipo.PICO,0,0,0,0,-1);
    }
}
