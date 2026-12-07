package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Nivel 5: Final con picos. 3 cuerdas, 3 estrellas, 2 burbujas, picos y 2 plataformas moviles.
// Solo 2 vidas y tiempo limite.
public class Nivel5 extends Nivel{

    public Nivel5(){
        super(5,"Final con picos");
    }

    @Override
    public String getFondo(){
        return "fondoMapa2.png";
    }

    @Override
    public int getVidas(){
        return 2;
    }

    @Override
    public int getLimiteSegundos(){
        return 120;
    }

    @Override
    public void construir(JuegoCutTheRope juego){
        juego.agregarNom(new Nom(62,405));
        juego.agregarEstrella(new Estrella(80,253));
        juego.agregarEstrella(new Estrella(29,135));
        juego.agregarEstrella(new Estrella(56,335));
        juego.agregarObstaculo(new ObstaculoMovil(110,290,84,22,100,0,4,Math.PI)); // plataforma de abajo
        juego.agregarObstaculo(new ObstaculoMovil(40,95,64,16,55,0,3.2,0)); // plataforma que tapa la subida por momentos
        juego.agregarBurbuja(new Burbuja(26,240));
        juego.agregarPicos(new Picos(0,0,76)); // picos en el techo, sobre la subida de la burbuja
        Caramelo caramelo=new Caramelo(134,190);
        juego.agregarCuerda(new Cuerda(204,45,caramelo.getParticula(),12,1.3)); // cuerda 0: derecha
        juego.agregarCuerda(new Cuerda(134,40,caramelo.getParticula(),12)); // cuerda 1: centro
        juego.agregarCuerda(new Cuerda(64,45,caramelo.getParticula(),12,1.3)); // cuerda 2: izquierda
        juego.agregarCaramelo(caramelo);
    }
}
