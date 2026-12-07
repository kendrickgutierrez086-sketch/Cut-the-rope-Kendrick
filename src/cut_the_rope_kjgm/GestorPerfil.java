/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

// Cambios al perfil del usuario. Devuelven null si salio bien, o el mensaje de error.
public class GestorPerfil {

    public static String cambiarNombre(String nuevo) {
        if (nuevo.isEmpty()) {
            return Textos.t("El nombre no puede estar vacío");
        }
        Usuario u = GestorUsuarios.usuarioActual;
        u.nombreCompleto = nuevo;
        if (!GestorUsuarios.guardar(u)) {
            return Textos.t("No se pudo guardar");
        }
        return null;
    }

    public static String cambiarClave(String actual, String nueva, String confirmar) {
        if (actual.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
            return Textos.t("Complete todos los campos");
        }
        Usuario u = GestorUsuarios.usuarioActual;
        if (!u.claveProtegida.equals(GestorUsuarios.proteger(actual))) {
            return Textos.t("La contraseña actual es incorrecta");
        }
        if (!GestorUsuarios.claveValida(nueva)) {
            return Textos.t("La nueva clave necesita 8 caracteres, mayúscula, minúscula, número y símbolo");
        }
        if (!nueva.equals(confirmar)) {
            return Textos.t("Las claves nuevas no coinciden");
        }
        u.claveProtegida = GestorUsuarios.proteger(nueva);
        if (!GestorUsuarios.guardar(u)) {
            return Textos.t("No se pudo guardar");
        }
        return null;
    }

    public static String cambiarAvatar(int numero) {
        Usuario u = GestorUsuarios.usuarioActual;
        u.avatar = numero;
        if (!GestorUsuarios.guardar(u)) {
            return Textos.t("No se pudo guardar");
        }
        return null;
    }
}
