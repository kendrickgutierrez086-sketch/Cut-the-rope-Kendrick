/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

import cut_the_rope_kjgm.GestorAudio;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import cut_the_rope_kjgm.*;

/**
 *
 * @author kendr
 */
public class JuegoCutTheRope extends JuegoBase{

    public enum Estado{
        JUGANDO,GANADO,PERDIDO
    }

    private final Nivel nivel;
    
   //cola eventos que hace el mouse con las cuerdas, se vacia en logica
    private final BlockingQueue<EventoJuego> cola=new LinkedBlockingQueue<>();
    //pila con el historial de cortes
    private final Stack<RegistroCorte> historial=new Stack<>();
    
    
    private final List<Cuerda> cuerdas=new ArrayList<>();
    private final List<Estrella> estrellas=new ArrayList<>();
    private final List<Obstaculo> obstaculos=new ArrayList<>();
    private final List<Burbuja> burbujas=new ArrayList<>();
    private final List<Picos> picos=new ArrayList<>();
    private Caramelo caramelo;
    private Nom nom;
    private boolean resuelto=false; //ya se comio el dulce?
    private double tiempoQuieto=0; //si el dulce no se mueve por mucho teimpo muere

    // Datos que lee tambien la pantalla (por eso son volatile)
    private volatile Estado estado=Estado.JUGANDO;
    private volatile int vidas;
    private volatile int fallos=0;
    private volatile int estrellasRecogidas=0;
    private volatile int estrellasTotales=0;
    private volatile int segundos=0;
    private volatile int puntajeFinal=0;

    public JuegoCutTheRope(Nivel nivel){
        this.nivel=nivel;
        vidas=nivel.getVidas(); // cada nivel puede dar sus propias vidas
        iniciar();
    }

    // ---------- Armado del nivel (lo usa Nivel.construir) ----------
    public void agregarNom(Nom n){
        nom=n;
        elementos.add(n);
    }

    public void agregarEstrella(Estrella e){
        estrellas.add(e);
        elementos.add(e);
    }

    public void agregarObstaculo(Obstaculo o){
        obstaculos.add(o);
        elementos.add(o);
    }

    public void agregarBurbuja(Burbuja b){
        burbujas.add(b);
        elementos.add(b);
    }

    public void agregarPicos(Picos p){
        picos.add(p);
        elementos.add(p);
    }

    public void agregarCuerda(Cuerda c){
        cuerdas.add(c);
        elementos.add(c);
    }

    public void agregarCaramelo(Caramelo c){
        caramelo=c;
        elementos.add(c);
    }

    // ---------- Ciclo del juego ----------
    @Override
    public void iniciar(){
        synchronized(candado){
            elementos.clear();
            cuerdas.clear();
            estrellas.clear();
            obstaculos.clear();
            burbujas.clear();
            picos.clear();
            cola.clear();
            tiempoQuieto=0;
            estrellasRecogidas=0;
            resuelto=false;
            nivel.construir(this);
            estrellasTotales=estrellas.size();
        }
    }

    // Empieza el nivel de cero (reintentar o reiniciar desde la pausa)
    public void reiniciarTodo(){
        synchronized(candado){
            vidas=nivel.getVidas();
            fallos=0;
            segundos=0;
            puntajeFinal=0;
            historial.clear();
            estado=Estado.JUGANDO;
            iniciar();
        }
    }

    // El hilo de logica llama esto 60 veces por segundo (ya con el candado puesto)
    @Override
    public void actualizar(double dt){
        if(estado!=Estado.JUGANDO){
            return;
        }
        procesarEventos();
        if(estado!=Estado.JUGANDO){
            return;
        }
        for(ElementoJuego e:elementos){
            e.actualizar(dt); // polimorfismo: cada elemento hace lo suyo
        }
        for(Burbuja b:burbujas){
            b.aplicarA(caramelo,dt); // la burbuja con el dulce dentro lo hace subir
        }
        for(int i=0;i<Fisica.ITERACIONES;i++){
            for(Cuerda c:cuerdas){
                c.resolver();
            }
        }
        for(Obstaculo o:obstaculos){
            o.resolver(caramelo); // el dulce rebota en los obstaculos
        }
        caramelo.sincronizar();
        nom.mirarA(caramelo.getX(),caramelo.getY());
        detectarColisiones();
    }

    private void detectarColisiones(){
        if(resuelto){
            return;
        }
        for(int i=0;i<estrellas.size();i++){
            Estrella e=estrellas.get(i);
            if(e.tocaA(caramelo)){
                e.recoger();
                cola.offer(EventoJuego.estrella(i));
            }
        }
        for(Burbuja b:burbujas){
            if(b.tocaA(caramelo)){
                b.atrapar();
                cola.offer(EventoJuego.burbuja());
            }
        }
        for(Picos p:picos){
            if(p.tocaA(caramelo)){
                resuelto=true;
                cola.offer(EventoJuego.pico());
                return;
            }
        }
        if(!algunaCuerdaSostiene()&&!algunaBurbujaConDulce()){
            // si el dulce queda quieto y sin cuerdas, se cuenta como caida (para no quedar atascado)
            Particula p=caramelo.getParticula();
            double v=Math.hypot(p.x-p.px,p.y-p.py)/Fisica.DT;
            tiempoQuieto=(v<8)?tiempoQuieto+Fisica.DT:0;
            if(tiempoQuieto>2.5){
                resuelto=true;
                cola.offer(EventoJuego.caida());
                return;
            }
        }else{
            tiempoQuieto=0;
        }
        if(nom.come(caramelo)){
            resuelto=true;
            cola.offer(EventoJuego.comido());
            return;
        }
        if(caramelo.getY()> Fisica.ALTO_MUNDO+40||caramelo.getX()<-40
                ||caramelo.getX()> Fisica.ANCHO_MUNDO+40||caramelo.getY()<-400){
            resuelto=true;
            cola.offer(EventoJuego.caida());
        }
    }

    // Saca los eventos de la cola, en el orden en que llegaron
    private void procesarEventos(){
        EventoJuego ev;
        while((ev=cola.poll())!=null){
            switch(ev.tipo){
                case CORTE:
                    procesarCorte(ev);
                    break;
                case ESTRELLA:
                    estrellasRecogidas++;
                    GestorAudio.efecto("acierto");
                    break;
                case CAIDA:
                    procesarCaida();
                    break;
                case COMIDO:
                    procesarVictoria();
                    break;
                case BURBUJA:
                    GestorAudio.efecto("acierto");
                    break;
                case PINCHAR:
                    procesarPinchazo(ev);
                    break;
                case PICO:
                    procesarCaida(); // los picos cuestan una vida
                    break;
            }
        }
    }

    private void procesarCorte(EventoJuego ev){
        for(int i=0;i<cuerdas.size();i++){
            int segmento=cuerdas.get(i).cortar(ev.x1,ev.y1,ev.x2,ev.y2);
            if(segmento>=0){
                historial.push(new RegistroCorte(segundos,i,segmento));
                GestorAudio.efecto("clic");
            }
        }
    }

    private void procesarPinchazo(EventoJuego ev){
        for(Burbuja b:burbujas){
            if(b.pinchar(ev.x1,ev.y1)){
                GestorAudio.efecto("clic");
            }
        }
    }

    private void procesarCaida(){
        vidas--;
        fallos++;
        GestorAudio.efecto("fallo");
        if(vidas>0){
            iniciar(); // vuelve a empezar el nivel con una vida menos
        }else{
            estado=Estado.PERDIDO;
        }
    }

    private void procesarVictoria(){
        puntajeFinal=calcularPuntaje();
        estado=Estado.GANADO;
        caramelo.ocultar(); // Nom se lo come
        nom.comer(); // empieza el gif de comer
        GestorAudio.efecto("victoria");
    }

    // 300 base + 200 por estrella - 50 por fallo + bonus por rapidez (hasta 270)
    private int calcularPuntaje(){
        int bonus=Math.max(0,90-segundos)*3;
        return Math.max(50,300+estrellasRecogidas*200-fallos*50+bonus);
    }

    // Lo llama el hilo del temporizador cada segundo
    public void sumarSegundo(){
        if(estado!=Estado.JUGANDO){
            return;
        }
        segundos++;
        int limite=nivel.getLimiteSegundos();
        if(limite>0&&segundos>=limite){
            estado=Estado.PERDIDO;
        }
    }

    // Lo llama la pantalla (hilo grafico). Solo agrega a la cola, es rapido.
    public void publicar(EventoJuego e){
        cola.offer(e);
    }

    @Override
    public void dibujar(Graphics2D g){
        synchronized(candado){
            for(ElementoJuego e:elementos){
                e.dibujar(g);
            }
        }
    }

    @Override
    public boolean verificarVictoria(){
        return estado==Estado.GANADO;
    }

    // ---------- Datos para la pantalla ----------
    public Estado getEstado(){
        return estado;
    }

    public int getVidas(){
        return vidas;
    }

    public int getFallos(){
        return fallos;
    }

    public int getSegundos(){
        return segundos;
    }

    public int getEstrellasRecogidas(){
        return estrellasRecogidas;
    }

    public int getEstrellasTotales(){
        return estrellasTotales;
    }

    public int getPuntajeParcial(){
        return estrellasRecogidas*100;
    }

    public int getPuntajeFinal(){
        return puntajeFinal;
    }

    private boolean algunaBurbujaConDulce(){
        for(Burbuja b:burbujas){
            if(b.isAtrapado()){
                return true;
            }
        }
        return false;
    }

    private boolean algunaCuerdaSostiene(){
        for(Cuerda c:cuerdas){
            if(c.sostieneCaramelo()){
                return true;
            }
        }
        return false;
    }

    public Nivel getNivel(){
        return nivel;
    }

    public Nom getNom(){
        return nom;
    }

    public Caramelo getCaramelo(){
        return caramelo;
    }

    public List<Burbuja> getBurbujas(){
        return burbujas;
    }

    public List<Cuerda> getCuerdas(){
        return cuerdas;
    }

    public int getCortes(){
        return historial.size();
    }

    // Estrellas que se muestran en el mapa (1 a 3): 1 por pasar el nivel y hasta 2 mas por las estrellas recogidas
    public int getEstrellasMapa(){
        if(estrellasTotales==0){
            return 1;
        }
        int extra=(int) Math.round(2.0*estrellasRecogidas/estrellasTotales);
        return Math.max(1,Math.min(3,1+extra));
    }
}
