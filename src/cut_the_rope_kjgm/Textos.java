/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cut_the_rope_kjgm;

import java.awt.Component;
import java.awt.Container;
import java.text.Normalizer;
import java.util.HashMap;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;

/**
 *
 * @author kendr
 */
// Idiomas: el texto en español es la "clave". Textos.t("Jugar") devuelve "Play" si el idioma es EN.
// Los acentos no importan: "Musica" y "Musica" se buscan igual. La ñ si se respeta.
public class Textos{

    public static String idioma="ES"; // "ES" o "EN"

    private static final HashMap<String,String> EN=new HashMap<>();

    static{
        EN.put(" (vacia)"," (empty)");
        EN.put(" cargada.\nEl mapa de niveles lo hacemos en el Paso 5."," loaded.\nThe level map comes in Step 5.");
        EN.put(" creada.\nEl mapa de niveles lo hacemos en el Paso 5."," created.\nThe level map comes in Step 5.");
        EN.put(" eliminada"," deleted");
        EN.put("?\nEsto no se puede deshacer.","?\nThis cannot be undone.");
        EN.put("Eliminar la partida ","Delete game ");
        EN.put("Audio","Audio");
        EN.put("Avatar guardado","Avatar saved");
        EN.put("Cambiar contraseña","Change password");
        EN.put("Cerrar sesion","Log out");
        EN.put("Configuracion","Settings");
        EN.put("Confirmar","Confirm");
        EN.put("Confirmar avatar","Confirm avatar");
        EN.put("Confirmar contraseña","Confirm password");
        EN.put("Confirmar contraseña nueva","Confirm new password");
        EN.put("Continuar partida","Continue game");
        EN.put("Contraseña","Password");
        EN.put("Contraseña actual","Current password");
        EN.put("Contraseña cambiada","Password changed");
        EN.put("Contraseña nueva","New password");
        EN.put("Crear cuenta","Create account");
        EN.put("Cuenta creada con exito","Account created successfully");
        EN.put("Datos personales","Personal data");
        EN.put("Elige tu avatar","Choose your avatar");
        EN.put("Eliminar partida","Delete game");
        EN.put("Estadisticas y ranking","Stats and ranking");
        EN.put("Guardar nombre","Save name");
        EN.put("Idioma","Language");
        EN.put("Idioma actual: ","Current language: ");
        EN.put("Ingresar","Log in");
        EN.put("Jugar","Play");
        EN.put("La partida esta vacia o dañada","The game is empty or damaged");
        EN.put("Los 3 espacios estan ocupados.\nQuieres eliminar una partida?","All 3 slots are full.\nDo you want to delete a game?");
        EN.put("Al menos 8 caracteres","At least 8 characters");
        EN.put("Musica activada","Music on");
        EN.put("Musica del mapa","Map music");
        EN.put("Musica del menu","Menu music");
        EN.put("Nivel ","Level ");
        EN.put("No hay partidas guardadas","No saved games");
        EN.put("No hay partidas para eliminar","No games to delete");
        EN.put("No se pudo crear la partida","Could not create the game");
        EN.put("Nombre completo","Full name");
        EN.put("Nombre guardado","Name saved");
        EN.put("Nueva partida","New game");
        EN.put("Partida ","Game ");
        EN.put("Partida 1","Game 1");
        EN.put("Partida 2","Game 2");
        EN.put("Partida 3","Game 3");
        EN.put("Pista ","Track ");
        EN.put("Probar","Try");
        EN.put("Proximamente","Coming soon");
        EN.put("Registrarse","Sign up");
        EN.put("Registro:","Registered:");
        EN.put("Registro: ","Registered: ");
        EN.put("Salir","Exit");
        EN.put("Silenciar todo","Mute all");
        EN.put("Sin espacio","No space");
        EN.put("Tiempo: ","Time: ");
        EN.put("Un numero","A number");
        EN.put("Un simbolo","A symbol");
        EN.put("Una mayuscula","An uppercase letter");
        EN.put("Una minuscula","A lowercase letter");
        EN.put("Usuario","Username");
        EN.put("Usuario (sin espacios)","Username (no spaces)");
        EN.put("Usuario:","Username:");
        EN.put("Usuario: ","Username: ");
        EN.put("Ver contraseña","Show password");
        EN.put("Ver contraseñas","Show passwords");
        EN.put("Volumen de la musica: ","Music volume: ");
        EN.put("Volumen de la musica: 70%","Music volume: 70%");
        EN.put("Volumen de los efectos: ","Effects volume: ");
        EN.put("Volumen de los efectos: 70%","Effects volume: 70%");
        EN.put("Volver","Back");
        EN.put("Ultima sesion:","Last session:");
        EN.put("Ultima sesion: ","Last session: ");
        EN.put("Complete todos los campos","Fill in all fields");
        EN.put("El usuario no puede tener espacios","The username cannot contain spaces");
        EN.put("Ese usuario ya existe","That username already exists");
        EN.put("La clave no cumple los requisitos","The password does not meet the requirements");
        EN.put("Las claves no coinciden","The passwords do not match");
        EN.put("Error al guardar el usuario","Error saving the user");
        EN.put("El usuario no existe","The user does not exist");
        EN.put("El archivo del usuario esta dañado","The user file is damaged");
        EN.put("Contraseña incorrecta","Incorrect password");
        EN.put("El nombre no puede estar vacio","The name cannot be empty");
        EN.put("No se pudo guardar","Could not save");
        EN.put("La contraseña actual es incorrecta","The current password is incorrect");
        EN.put("La nueva clave necesita 8 caracteres, mayuscula, minuscula, numero y simbolo","The new password needs 8 characters, an uppercase letter, a lowercase letter, a number and a symbol");
        EN.put("Las claves nuevas no coinciden","The new passwords do not match");
        EN.put("Puntaje: ","Score: ");
        EN.put("Vidas: ","Lives: ");
        EN.put("Nivel bloqueado: supera el anterior","Level locked: beat the previous one");
        EN.put("Primer corte","First cut");
        EN.put("El pendulo","The pendulum");
        EN.put("El muro","The wall");
        EN.put("Burbujas","Bubbles");
        EN.put("Final con picos","Spiky finale");
        EN.put("Nivel desbloqueado!","Level unlocked!");
        EN.put("Completaste todos los niveles!","You completed all the levels!");
        EN.put("Pantalla de prueba: aqui ira el juego","Test screen: the game goes here");
        EN.put("Ganar nivel (prueba)","Win level (test)");
        EN.put("Perder nivel (prueba)","Lose level (test)");
        EN.put("Volver al mapa","Back to map");
        EN.put("Nivel perdido, intenta de nuevo","Level failed, try again");
        EN.put("Fallos: ","Fails: ");
        EN.put("Pausa","Pause");
        EN.put("Reanudar","Resume");
        EN.put("Reiniciar nivel","Restart level");
        EN.put("Ajustar audio","Adjust audio");
        EN.put("Guardar y salir al mapa","Save and exit to map");
        EN.put("Nivel superado!","Level complete!");
        EN.put("Cortes: ","Cuts: ");
        EN.put("Estrellas: ","Stars: ");
        EN.put("Resumen del nivel","Level summary");
        EN.put("Te quedaste sin vidas.","You ran out of lives.");
        EN.put("Se acabo el tiempo.","Time is up.");
        EN.put("Anuncios","Ads");
        EN.put("Anuncios: activados","Ads: on");
        EN.put("Anuncios: desactivados","Ads: off");
        EN.put("Anuncio","Ad");
        EN.put("Cerrar anuncio","Close ad");
        EN.put("Nivel perdido","Level failed");
        EN.put("Reintentar","Retry");
    }

    // Quita los acentos pero deja la ñ
    private static String normalizar(String s){
        boolean simple=true;
        for(int i=0;i<s.length();i++){
            if(s.charAt(i)>127){
                simple=false;
                break;
            }
        }
        if(simple){
            return s;
        }
        String n=Normalizer.normalize(s,Normalizer.Form.NFD);
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<n.length();i++){
            char c=n.charAt(i);
            if(Character.getType(c)==Character.NON_SPACING_MARK){
                char ant=sb.length()>0?sb.charAt(sb.length()-1):' ';
                if(c=='\u0303'&&(ant=='n'||ant=='N')){
                    sb.append(c);
                }
                continue;
            }
            if(c=='\u00BF'||c=='\u00A1'){
                continue;
            }
            sb.append(c);
        }
        return Normalizer.normalize(sb.toString(),Normalizer.Form.NFC);
    }

    public static String t(String texto){
        if(texto==null){
            return "";
        }
        if("EN".equals(idioma)){
            String ingles=EN.get(normalizar(texto));
            if(ingles!=null){
                return ingles;
            }
        }
        return texto;
    }

    // Toma el idioma guardado en el perfil del usuario que inicio sesion
    public static void cargarDeUsuario(){
        Usuario u=GestorUsuarios.usuarioActual;
        if(u!=null&&u.idioma!=null){
            idioma=u.idioma;
        }
    }

    // Cambia el idioma y lo guarda en el perfil
    public static void cambiar(String nuevo){
        idioma=nuevo;
        Usuario u=GestorUsuarios.usuarioActual;
        if(u!=null){
            u.idioma=nuevo;
            GestorUsuarios.guardar(u);
        }
    }

    // RECURSIVIDAD: recorre todos los componentes de la ventana (y los que van dentro de
    // paneles) y traduce los textos de etiquetas y botones.
    // Caso base: un componente que no es contenedor. Caso recursivo: un contenedor con hijos.
    public static void traducir(Container contenedor){
        for(Component c:contenedor.getComponents()){
            if(c instanceof JLabel||c instanceof AbstractButton){
                JComponent jc=(JComponent) c;
                String actual=(c instanceof JLabel)?((JLabel) c).getText():((AbstractButton) c).getText();
                Object guardado=jc.getClientProperty("textoOriginal");
                if(guardado==null){ // la primera vez guarda el texto original (español)
                    guardado=actual==null?"":actual;
                    jc.putClientProperty("textoOriginal",guardado);
                }
                String nuevo=t((String) guardado);
                if(c instanceof JLabel){
                    ((JLabel) c).setText(nuevo);
                }else{
                    ((AbstractButton) c).setText(nuevo);
                }
            }
            if(c instanceof Container){
                traducir((Container) c); // llamada recursiva
            }
        }
    }
}
