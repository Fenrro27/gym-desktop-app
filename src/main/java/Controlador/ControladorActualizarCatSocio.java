/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaMensaje;
import Vista.VistaModificarCategoria;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 *
 * @author kjba2
 */
public class ControladorActualizarCatSocio implements ActionListener {

    private VistaModificarCategoria vModCat;
    private Session sesion;
    private Transaction tr;
    private Socio socio;

    public ControladorActualizarCatSocio(Session sesion) {
        this.sesion = sesion;

        vModCat = new VistaModificarCategoria();
        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        vModCat.setLocationRelativeTo(null);
        vModCat.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vModCat.setResizable(false);
        addListeners();

        vModCat.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        try {
            switch (e.getActionCommand()) {

                case "Buscar":
                    tr = sesion.beginTransaction();
                    vModCat.jButtonActualizarCategoria.setEnabled(false);
                    try {
                        socio = SocioDAO.getSocio(sesion, vModCat.jTextFieldNumeroSocio.getText());

                        tr.commit();
                        vModCat.jLabelCategoria.setText("" + socio.getCategoria());
                        vModCat.jLabelNombre.setText(socio.getNombre());
                        vModCat.jButtonActualizarCategoria.setEnabled(true);

                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "No se ha encontrado ningun socio\n" + ex.getMessage());
                    }
                    break;
                case "Actualizar Categoria":
                    if (getCategoria() == 'Z') {
                        VistaMensaje.mostrarMensajeDeError(vModCat, "Error al insertar", "No ha seleccionado ninguna categoria");
                        break;
                    }

                    tr = sesion.beginTransaction();
                    try {

                        SocioDAO.actualizarCatSocio(sesion, socio.getNumeroSocio(), "" + getCategoria());
                        tr.commit();
                        vModCat.dispose();
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "No se ha encontrado ningun socio\n" + ex.getMessage());
                    }

                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(null, "Funcion no Implementada", "Error: Funcion no implementada en el programa");

            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }

    }

    private void addListeners() {
        vModCat.jButtonBuscar.addActionListener(this);
        vModCat.jButtonActualizarCategoria.addActionListener(this);
    }

    private char getCategoria() {
        switch (vModCat.jComboBoxCategoriaSocio.getSelectedIndex()) {
            case 1:
                return 'A';
            case 2:
                return 'B';
            case 3:
                return 'C';
            case 4:
                return 'D';
            case 5:
                return 'E';
            default:
                return 'Z';//en caso de que no se haya elegido nada
        }

    }
}
