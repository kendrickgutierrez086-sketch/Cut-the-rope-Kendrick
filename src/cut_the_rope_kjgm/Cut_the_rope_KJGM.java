/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;

/** Proyecto de Programacion II Kendrick Joad Gutierrez Maldonado 22611069
 * Cut the rope
 * 21/11/2026
 * @author kendr
 */
import javax.swing.SwingUtilities;
public class Cut_the_rope_KJGM {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        SwingUtilities.invokeLater(() -> {
            Navegador.irA(new PantallaLogin());
        });
   
    }
    
}
