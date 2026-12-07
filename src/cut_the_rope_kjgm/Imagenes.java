/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package cut_the_rope_kjgm;
/**
 *
 * @author kendr
 */

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class Imagenes {
    
    //sacar los avatares para perfiles
    public static ImageIcon avatar(int numero, int tamaño) {
        URL url=Imagenes.class.getResource("/imagenes/avatar"+numero+".png");
        if (url==null) {
            return null;
        }
        Image img=new ImageIcon(url).getImage()
                .getScaledInstance(tamaño, tamaño, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
