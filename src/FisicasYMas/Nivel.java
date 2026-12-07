/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Clase base de los niveles. Cada nivel hijo arma sus cuerdas, estrellas y obstaculos.
public abstract class Nivel{

    protected final int numero;
    protected final String nombre;

    public Nivel(int numero,String nombre){
        this.numero=numero;
        this.nombre=nombre;
    }

    public int getNumero(){
        return numero;
    }

    public String getNombre(){
        return nombre;
    }

    // Imagen de fondo del nivel (cada nivel puede usar la suya)
    public String getFondo(){
        return "fondoNivel.png";
    }

    // Tiempo maximo en segundos (0 = sin limite)
    public int getLimiteSegundos(){
        return 0;
    }

    // Vidas con las que empieza el nivel
    public int getVidas(){
        return 3;
    }

    // Agrega los elementos al juego. El orden es el orden en que se dibujan.
    public abstract void construir(JuegoCutTheRope juego);

    // Devuelve el nivel o null si todavia no esta hecho
    public static Nivel crear(int numero){
        switch(numero){
            case 1:
                return new Nivel1();
            case 2:
                return new Nivel2();
            case 3:
                return new Nivel3();
            case 4:
                return new Nivel4();
            case 5:
                return new Nivel5();
            default:
                return null;
        }
    }
}
