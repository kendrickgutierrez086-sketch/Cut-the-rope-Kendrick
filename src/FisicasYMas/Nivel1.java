/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Nivel 1: Primer corte. 1 cuerda, 1 estrella, sin obstaculos.
public class Nivel1 extends Nivel{

    public Nivel1(){
        super(1,"Primer corte");
    }

    @Override
    public void construir(JuegoCutTheRope juego){
        double centro=Fisica.ANCHO_MUNDO/2;
        juego.agregarNom(new Nom(centro,395));
        juego.agregarEstrella(new Estrella(centro,290));
        Caramelo caramelo=new Caramelo(centro,190);
        juego.agregarCuerda(new Cuerda(centro,45,caramelo.getParticula(),12));
        juego.agregarCaramelo(caramelo);
    }
}
