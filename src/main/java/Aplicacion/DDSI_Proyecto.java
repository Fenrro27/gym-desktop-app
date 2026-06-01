/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Aplicacion;

import Controlador.ControladorLogin;
import Vista.VistaMensaje;
import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/**
 *
 * @author fenrro
 */
public class DDSI_Proyecto {

    public static void main(String[] args) {
        try {//FlatDarkLaf()
            UIManager.setLookAndFeel(new FlatDarculaLaf());
            
        } catch (UnsupportedLookAndFeelException ex) {
            
            VistaMensaje.mostrarMensajeDeError(null,"Error","Fallo al aplicar LookAndFeel");
        }
    

    Controlador.ControladorLogin cl = new ControladorLogin();
    

}
}
