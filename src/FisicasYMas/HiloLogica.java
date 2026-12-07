/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
//cola con eventos juego
public class HiloLogica extends Thread{

    private final JuegoBase juego;
    private volatile boolean activo=true;
    private volatile boolean pausado=false;

    public HiloLogica(JuegoBase juego){
        super("Hilo-Logica");
        this.juego=juego;
        setDaemon(true);
    }

    public void pausar(boolean valor){
        pausado=valor;
    }

    //esperar hilo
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
                long ahora=System.nanoTime();
                if(pausado){
                    anterior=ahora;
                    Thread.sleep(20);
                    continue;
                }
                acumulado+=(ahora-anterior)/1.0e9;
                anterior=ahora;
                if(acumulado>0.25){
                    acumulado=0.25;
                }
                //pone un limite a la cantidad de eventos acumulados para que el juego no aga bomb
                while(acumulado>=Fisica.DT){
                    synchronized(juego.getCandado()){
                        juego.actualizar(Fisica.DT);
                    }
                    acumulado-=Fisica.DT;
                }
                Thread.sleep(4);
            }catch(InterruptedException e){
                break;
            }
        }
    }
}
