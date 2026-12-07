/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
//Cronometro
public class HiloTemporizador extends Thread{

    private final JuegoCutTheRope juego;
    private volatile boolean activo=true;
    private volatile boolean pausado=false;

    public HiloTemporizador(JuegoCutTheRope juego){
        super("Hilo-Temporizador");
        this.juego=juego;
        setDaemon(true);
    }

    public void pausar(boolean valor){
        pausado=valor;
    }

    public void detener(){
        activo=false;
        interrupt();
        try{
            join(1000);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run(){
        long anterior=System.nanoTime();
        double acumulado=0;
        while(activo){
            try{
                Thread.sleep(50);
                long ahora=System.nanoTime();
                if(!pausado){
                    acumulado+=(ahora-anterior)/1.0e9;
                }
                anterior=ahora;
                while(acumulado>=1.0){
                    acumulado-=1.0;
                    synchronized(juego.getCandado()){
                        juego.sumarSegundo();
                    }
                }
            }catch(InterruptedException e){
                break;
            }
        }
    }
}
