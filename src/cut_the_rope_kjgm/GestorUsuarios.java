/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

import java.io.*;
import java.security.MessageDigest;
import java.util.Date;

public class GestorUsuarios {

    public static final String CARPETA_DATOS="datos";
    public static Usuario usuarioActual;

    //ruta de las cosas
    private static File carpetaUsuario(String nombre) {
        return new File(CARPETA_DATOS + File.separator + nombre);
    }

    private static File archivoPerfil(String nombre) {
        return new File(carpetaUsuario(nombre), "perfil.dat");
    }

    public static boolean existe(String nombre) {
        return archivoPerfil(nombre).exists();
    }

    // encriptar contraseña
    public static String proteger(String clave) {
        try {
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            byte[] bytes=md.digest(clave.getBytes("UTF-8"));
            StringBuilder sb=new StringBuilder();
            for (byte b:bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo proteger la clave");
        }
    }

    // la contra tiene mayusculas, numeros?
    public static boolean tieneLongitud(String c) {
        return c.length()>=8;
    }

    public static boolean tieneMayuscula(String c) {
        for (char ch:c.toCharArray()) {
            if (Character.isUpperCase(ch)) return true;
        }
        return false;
    }

    public static boolean tieneMinuscula(String c) {
        for (char ch : c.toCharArray()) {
            if (Character.isLowerCase(ch)) return true;
        }
        return false;
    }

    public static boolean tieneNumero(String c) {
        for (char ch : c.toCharArray()) {
            if (Character.isDigit(ch)) return true;
        }
        return false;
    }

    public static boolean tieneSimbolo(String c) {
        for (char ch : c.toCharArray()) {
            if (!Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch)) return true;
        }
        return false;
    }

    public static boolean claveValida(String c) {
        return tieneLongitud(c) && tieneMayuscula(c) && tieneMinuscula(c)
                && tieneNumero(c) && tieneSimbolo(c);
    }

    // guardar o cargar el archivo donde para el guardado del usuario
    public static boolean guardar(Usuario u) {
        try {
            File carpeta=carpetaUsuario(u.nombreUsuario);
            carpeta.mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(archivoPerfil(u.nombreUsuario)))) {
                out.writeObject(u);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    //null si el archivo est malo o no hay
    public static Usuario cargar(String nombre) {
        File f = archivoPerfil(nombre);
        if (!f.exists()) return null;
        try (ObjectInputStream in=new ObjectInputStream(new FileInputStream(f))) {
            return (Usuario) in.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    // registro
    public static String registrar(String usuario, String nombre, String clave, String confirmar) {
        if (usuario.isEmpty() || nombre.isEmpty() || clave.isEmpty() || confirmar.isEmpty()) {
            return Textos.t("Complete todos los campos");
        }
        if (usuario.contains(" ")) {
            return Textos.t("El usuario no puede tener espacios");
        }
        if (existe(usuario)) {
            return Textos.t("Ese usuario ya existe");
        }
        if (!claveValida(clave)) {
            return Textos.t("La clave no cumple los requisitos");
        }
        if (!clave.equals(confirmar)) {
            return Textos.t("Las claves no coinciden");
        }

        Usuario u = new Usuario();
        u.nombreUsuario = usuario;
        u.nombreCompleto = nombre;
        u.claveProtegida = proteger(clave);
        u.fechaRegistro = new Date();
        u.ultimaSesion = new Date();

        new File(carpetaUsuario(usuario), "partidas").mkdirs();
        if (!guardar(u)) {
            return Textos.t("Error al guardar el usuario");
        }
        return null;
    }

    //iniciar sesion
    public static String iniciarSesion(String usuario, String clave) {
        if (usuario.isEmpty() || clave.isEmpty()) {
            return Textos.t("Complete todos los campos");
        }
        if (!existe(usuario)) {
            return Textos.t("El usuario no existe");
        }
        Usuario u = cargar(usuario);
        if (u == null) {
            return Textos.t("El archivo del usuario está dañado");
        }
        if (!u.claveProtegida.equals(proteger(clave))) {
            return Textos.t("Contraseña incorrecta");
        }
        u.ultimaSesion = new Date();
        guardar(u);
        usuarioActual = u;
        return null;
    }
}
