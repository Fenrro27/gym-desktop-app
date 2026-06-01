/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Config.HibernateUtilMariaDB;
import Config.HibernateUtilOracle;
import Vista.VistaLogin;
import Vista.VistaMensaje;
import static Vista.VistaMensaje.mostrarMensajeDeError;
import java.awt.Component;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import org.hibernate.SessionFactory;

/**
 *
 * @author fenrro
 */
public class ControladorLogin implements ActionListener {

    private SessionFactory sf;
    private VistaLogin vLogin;
    private ControladorPrincipal controladorP;

    public ControladorLogin() {

        vLogin = new VistaLogin();

        addListeners();

        vLogin.setLocationRelativeTo(null);
        vLogin.setVisible(true);

        vLogin.jComboBoxServidores.setSelectedIndex(0);
    }

    private void conectarBD() {
        try {
            sf=null;
            if (vLogin.jComboBoxServidores.getSelectedIndex() != 0) {
                System.out.println("Base de datos electa Oracle");
                sf = HibernateUtilOracle.getSessionFactory();
            } else {
                System.out.println("Base de datos electa MariaBD");
                sf = HibernateUtilMariaDB.getSessionFactory();
            }
            System.out.println("Conexión Correcta con Hibernate");

        } catch (ExceptionInInitializerError e) {
            Throwable cause = e.getCause();
            VistaMensaje.mostrarMensajeDeError(null, "Error","Error en la conexión. Revise el fichero .cfg.xml: " + cause.getMessage());
        }

    }

    private void desconectarBD() {
        sf = null;
        VistaMensaje.mostrarMensajeDeInformacion(null, "DesconectarBD", "Se ha desconectado correctamente\nde la base de datos");
        System.out.println("Desconectado de la BD");
    }

    /**
     * Metodo que sirve para realizar acciones cuando se recibe un estimulo del
     * frame
     *
     * @param e parametro pasado por el propio frame
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Conectar":
                try {
                conectarBD();
                if (sf != null) {
                    vLogin.dispose();//elimina un frame
                    controladorP = new ControladorPrincipal(sf);
                    
                }
            } catch (Exception ex) {
                VistaMensaje.mostrarMensajeDeError(null,"Error", "Error: "+ex.getMessage());
            }
            break;

            case "Salir":
                vLogin.dispose();//elimina un frame
                System.exit(0);
                break;
        }
        
    }

    /**
     * Prepara el programa para recibir estimulos del frame que invoca
     */
    private void addListeners() {
        vLogin.jButtonSalirDialogoConexion.addActionListener(this);
        vLogin.jButtonConectar.addActionListener(this);
    }

      
}
