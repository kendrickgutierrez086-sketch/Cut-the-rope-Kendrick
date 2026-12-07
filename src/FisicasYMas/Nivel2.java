/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Nivel 2: El pendulo. 2 cuerdas, 2 estrellas y 1 obstaculo fijo.
// Solucion: cortar la cuerda izquierda (el dulce se balancea a la derecha y toma la 1ra estrella)
// y cortar la derecha cuando el dulce llega arriba a la derecha: cae a Nom tomando la 2da estrella.
public class Nivel2 extends Nivel{

    public Nivel2(){
        super(2,"El pendulo");
    }

    @Override
    public void construir(JuegoCutTheRope juego){
        juego.agregarNom(new Nom(272,400));
        juego.agregarEstrella(new Estrella(292,200));
        juego.agregarEstrella(new Estrella(286,305));
        juego.agregarObstaculo(new Obstaculo(15,335,100,28)); // si el dulce cae a la izquierda, se queda aqui
        Caramelo caramelo=new Caramelo(167,190);
        juego.agregarCuerda(new Cuerda(100,50,caramelo.getParticula(),12)); // cuerda 0: izquierda
        juego.agregarCuerda(new Cuerda(234,50,caramelo.getParticula(),12)); // cuerda 1: derecha
        juego.agregarCaramelo(caramelo);
    }
}
