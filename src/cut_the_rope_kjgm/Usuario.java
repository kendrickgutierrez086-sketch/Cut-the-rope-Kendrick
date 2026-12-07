/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

import java.io.Serializable;
import java.util.Date;

public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    public String nombreUsuario;
    public String nombreCompleto;
    public String claveProtegida;  
    public Date fechaRegistro;
    public Date ultimaSesion;
    public int avatar=1;   
    public String idioma="ES";
    public int volumenMusica=70;
    public int volumenEfectos=70;
    public int puntajeGeneral=0;

    public int pistaMenu = 0;
    public int pistaMapa = 0;
    public boolean silenciado = false;
    public boolean musicaDesactivada = false;
    public boolean anunciosDesactivados = false; // los anuncios estan activos por defecto

    public int pistaMenuElegida() {
        return pistaMenu == 0 ? 1 : pistaMenu;
    }

    public int pistaMapaElegida() {
        return pistaMapa == 0 ? 2 : pistaMapa;
    }
}
