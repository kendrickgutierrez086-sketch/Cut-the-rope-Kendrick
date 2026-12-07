package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Nivel 4: Burbujas. 3 cuerdas, 3 estrellas, una burbuja y una plataforma que se mueve.
public class Nivel4 extends Nivel{

    public Nivel4(){
        super(4,"Burbujas");
    }

    @Override
    public void construir(JuegoCutTheRope juego){
        juego.agregarNom(new Nom(262,405));
        juego.agregarEstrella(new Estrella(254,253));
        juego.agregarEstrella(new Estrella(305,135));
        juego.agregarEstrella(new Estrella(278,335));
        juego.agregarObstaculo(new ObstaculoMovil(140,290,84,22,100,0,4,0)); // plataforma que va y viene
        juego.agregarBurbuja(new Burbuja(308,240));
        Caramelo caramelo=new Caramelo(200,190);
        juego.agregarCuerda(new Cuerda(130,45,caramelo.getParticula(),12,1.3)); // cuerda 0: izquierda
        juego.agregarCuerda(new Cuerda(200,40,caramelo.getParticula(),12)); // cuerda 1: centro
        juego.agregarCuerda(new Cuerda(270,45,caramelo.getParticula(),12,1.3)); // cuerda 2: derecha
        juego.agregarCaramelo(caramelo);
    }
}
