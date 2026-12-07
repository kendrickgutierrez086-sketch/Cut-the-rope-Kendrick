/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FIsicasYMas;

/**
 *
 * @author kendr
 */
// Un punto con masa. Se mueve con el metodo de Verlet: usa la posicion actual y la anterior.
public class Particula{

    public double x;
    public double y;
    public double px; // posicion anterior
    public double py;
    public double invMasa; // 1/masa. Si es 0, el punto esta fijo

    public Particula(double x,double y,double invMasa){
        this.x=x;
        this.y=y;
        this.px=x;
        this.py=y;
        this.invMasa=invMasa;
    }

    public void integrar(double dt){
        if(invMasa==0){
            return;
        }
        double vx=(x-px)*Fisica.AMORTIGUACION;
        double vy=(y-py)*Fisica.AMORTIGUACION;
        px=x;
        py=y;
        x+=vx;
        y+=vy+Fisica.GRAVEDAD*dt*dt;
    }
}
