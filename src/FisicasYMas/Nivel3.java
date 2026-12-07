/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Nivel 3: El muro. 3 cuerdas, 3 estrellas y un muro.
// Solucion: 1) cortar la cuerda del centro (el dulce baja un poco, 1ra estrella),
// 2) cortar la izquierda (se balancea a la derecha por encima del muro, 2da estrella),
// 3) cortar la derecha cuando esta arriba a la derecha: cae a Nom pasando por la 3ra estrella.
public class Nivel3 extends Nivel{

    public Nivel3(){
        super(3,"El muro");
    }

    @Override
    public void construir(JuegoCutTheRope juego){
        juego.agregarNom(new Nom(258,400));
        juego.agregarEstrella(new Estrella(167,227));
        juego.agregarEstrella(new Estrella(287,250));
        juego.agregarEstrella(new Estrella(262,338));
        juego.agregarObstaculo(new Obstaculo(160,285,30,195));
        Caramelo caramelo=new Caramelo(167,195);
        // las cuerdas de los lados estan flojas (holgura 1.3): el dulce baja un poco al cortar la del centro
        juego.agregarCuerda(new Cuerda(100,45,caramelo.getParticula(),12,1.3)); // cuerda 0: izquierda
        juego.agregarCuerda(new Cuerda(167,40,caramelo.getParticula(),12)); // cuerda 1: centro
        juego.agregarCuerda(new Cuerda(234,45,caramelo.getParticula(),12,1.3)); // cuerda 2: derecha
        juego.agregarCaramelo(caramelo);
    }
}
