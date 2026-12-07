/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cut_the_rope_kjgm;

import java.io.File;

/**
 *
 * @author kendr
 */
// Herramienta para cambiar el nombre de usuario con el que se inicia sesion.
// No es parte del juego: se ejecuta aparte con clic derecho > Run File (Shift+F6).
// Antes de usarla, cierra el juego.
public class RenombrarUsuario{

    public static void main(String[] args){
        String viejo="Serote0"; // escribe aqui el usuario que ya existe
        String nuevo="ElAdmin"; // escribe aqui el nombre nuevo
        System.out.println(renombrar(viejo,nuevo));
    }

    // Cambia el nombre de usuario. Devuelve un mensaje con el resultado.
    public static String renombrar(String viejo,String nuevo){
        if(viejo.isEmpty()||nuevo.isEmpty()){
            return "Escribe los dos nombres";
        }
        if(nuevo.contains(" ")){
            return "El nombre nuevo no puede tener espacios";
        }
        if(!GestorUsuarios.existe(viejo)){
            return "No existe el usuario "+viejo;
        }
        if(GestorUsuarios.existe(nuevo)){
            return "Ya existe un usuario llamado "+nuevo;
        }
        Usuario u=GestorUsuarios.cargar(viejo);
        if(u==null){
            return "El archivo del usuario esta dañado";
        }
        File carpetaVieja=new File(GestorUsuarios.CARPETA_DATOS+File.separator+viejo);
        File carpetaNueva=new File(GestorUsuarios.CARPETA_DATOS+File.separator+nuevo);
        // la carpeta lleva todo: perfil, preferencias y partidas
        if(!carpetaVieja.renameTo(carpetaNueva)){
            return "No se pudo renombrar la carpeta (cierra el juego e intenta de nuevo)";
        }
        u.nombreUsuario=nuevo;
        if(!GestorUsuarios.guardar(u)){
            return "Se renombro la carpeta pero no se pudo guardar el perfil";
        }
        return "Listo: "+viejo+" ahora es "+nuevo+". Entra con el nombre nuevo y la misma contraseña.";
    }
}
