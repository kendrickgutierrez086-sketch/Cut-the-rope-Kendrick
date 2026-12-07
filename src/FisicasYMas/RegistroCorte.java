/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Un corte hecho por el jugador. Se guarda en la PILA de historial de cortes.
public class RegistroCorte{

    public final int segundo; // en que segundo del nivel se hizo
    public final int cuerda; // cual cuerda
    public final int segmento; // cual segmento de la cuerda

    public RegistroCorte(int segundo,int cuerda,int segmento){
        this.segundo=segundo;
        this.cuerda=cuerda;
        this.segmento=segmento;
    }
}
