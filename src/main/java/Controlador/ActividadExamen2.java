/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Monitor;
import Modelo.MonitorDAO;
import Modelo.Socio;
import Vista.ConsultaActividad;
import Vista.VistaMensaje;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 *
 * @author kjba2
 */
public class ActividadExamen2 implements ActionListener {

    private ConsultaActividad consul;
    private Session sesion;
    private Transaction tr;
    private ArrayList<Socio> socioCat;

    public ActividadExamen2(Session sesion) {
        this.sesion = sesion;
        consul = new ConsultaActividad();

        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        consul.setLocationRelativeTo(null);
        consul.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        consul.setResizable(false);
        addListeners();

        consul.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {
                case "Ver Cuota":

                    Actividad a = ActividadDAO.getActividad(sesion, consul.jTextFieldIDActividad.getText());

                    if (a == null) {
                        VistaMensaje.mostrarMensajeDeAdvertencia(null, "Alerta", "No se ha encontrado ninguna Actividad");
                        break;
                    }
                    Monitor m = a.getMonitorResponsable();
                    consul.jLabelNombMonitor.setText(m.getNombre());
                    int nSocios = a.getSocioSet().size();
                    consul.jLabelNumSocios.setText(nSocios + "");
                    float precioBase = a.getPrecioBaseMes();
                    consul.jLabelPrecioBase.setText(precioBase + "");
                    float total = (nSocios * precioBase);
                    consul.jLabelCuotaMensual.setText(total + "€");

                    float totalDescuento = 0;
                    for (Socio s : a.getSocioSet()) {

                        switch (s.getCategoria()) {
                            case 'A':
                                totalDescuento += precioBase;
                                break;
                            case 'B':
                                totalDescuento += (float) (precioBase * 0.9);
                                break;
                            case 'C':
                                totalDescuento += (float) (precioBase * 0.8);
                                break;
                            case 'D':
                                totalDescuento += (float) (precioBase * 0.7);
                                break;
                            case 'E':
                                totalDescuento += (float) (precioBase * 0.6);
                                break;
                        }

                    }
                    consul.jLabelCuotaDescuento.setText(totalDescuento + "€");
                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(null, "Funcion no Implementada", "Error: Funcion no implementada en el programa");

            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }

    }

    private void addListeners() {
        consul.jButtonVerCuota.addActionListener(this);
    }

}
