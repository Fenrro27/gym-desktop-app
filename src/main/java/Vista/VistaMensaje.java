/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import java.awt.Component;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import org.hibernate.SessionFactory;

/**
 *
 * @author kjba2
 */
public class VistaMensaje {
    public static void mostrarMensajeDeError(Component padre,String titulo, String mensaje){
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
    public static void mostrarMensajeDeInformacion(Component padre,String titulo, String mensaje){
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
    public static void mostrarMensajeDeAdvertencia(Component padre,String titulo, String mensaje){
        JOptionPane.showMessageDialog(padre,  mensaje,titulo, JOptionPane.WARNING_MESSAGE);
    }
    /**
     * Devuelven un int:
     * 0 - Aceptar, Sí
     * 1 - No
     * 
     * @param padre
     * @param titulo
     * @param mensaje
     * @return 
     */
    public static int mostrarPregunta(Component padre, String titulo, String mensaje){
        return JOptionPane.showConfirmDialog(padre, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    }
    
  
    
}
