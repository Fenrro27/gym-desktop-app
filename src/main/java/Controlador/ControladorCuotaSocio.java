/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaActividad;
import Vista.VistaCuotaSocio;
import Vista.VistaMensaje;
import Vista.VistaModificarCategoria;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 *
 * @author kjba2
 */
public class ControladorCuotaSocio implements ActionListener {

    private VistaCuotaSocio vCuotaSocio;
    private Session sesion;
    private Transaction tr;
    private ArrayList<Object[]> actividadesPrecio;

    private Socio socio;
    private DefaultTableModel modeloTablaActividades;

    public ControladorCuotaSocio(Session sesion) {
        this.sesion = sesion;
        vCuotaSocio = new VistaCuotaSocio();
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int colum) {
                return false;
            }
        };
        vCuotaSocio.jTableCuotaActividad.setModel(modeloTablaActividades);

        dibujarTablaActividades(vCuotaSocio);

        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        vCuotaSocio.setLocationRelativeTo(null);
        vCuotaSocio.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        vCuotaSocio.setResizable(false);
        addListeners();

        vCuotaSocio.setVisible(true);
       
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {
                case "Ver Cuota":
                    tr = sesion.beginTransaction();
                    try {
                        vaciarTablaActividades();
                        socio = SocioDAO.getSocio(sesion, vCuotaSocio.jTextFieldCodSocio.getText());
                        actividadesPrecio = ActividadDAO.listaActividadesSocioNombreYPrecio(sesion, vCuotaSocio.jTextFieldCodSocio.getText());
                        if (actividadesPrecio == null) {

                            VistaMensaje.mostrarMensajeDeAdvertencia(vCuotaSocio, "Alerta", "No se ha encontrado ningun socio");

                            break;

                        }
                        rellenarTablaActividades(actividadesPrecio);

                        int nFilas = vCuotaSocio.jTableCuotaActividad.getRowCount();
                        vCuotaSocio.jLabelNumActividad1.setText("" + nFilas);
                        vCuotaSocio.jLabelCatSocio.setText("" + socio.getCategoria());
                        int total = 0;
                        for (int i = 0; i < nFilas; i++) {
                            total += (int) vCuotaSocio.jTableCuotaActividad.getValueAt(i, 1);
                        }
                        vCuotaSocio.jLabelCuotaMensual.setText(total + "€");

                        float totalDescuento = 0;

                        switch (socio.getCategoria()) {
                            case 'A':
                                totalDescuento = total;
                                break;
                            case 'B':
                                totalDescuento = (float) (total * 0.9);
                                break;
                            case 'C':
                                totalDescuento = (float) (total * 0.8);
                                break;
                            case 'D':
                                totalDescuento = (float) (total * 0.7);
                                break;
                            case 'E':
                                totalDescuento = (float) (total * 0.6);
                                break;
                            default:
                                VistaMensaje.mostrarMensajeDeError(vCuotaSocio, "Error", "Error en switch");
                                
                        }

                        vCuotaSocio.jLabelTotalDescuento.setText(totalDescuento + "€");

                        tr.commit();
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(vCuotaSocio, "Error", "Error al ver la cuota\n" + ex.getMessage());
                    }

                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(vCuotaSocio, "Funcion no Implementada", "Error: Funcion no implementada en el programa");

            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(vCuotaSocio, "Error", ex.getMessage());
        }
    }

    public void addListeners() {
        vCuotaSocio.jButtonVerCuota.addActionListener(this);
    }

    public void dibujarTablaActividades(VistaCuotaSocio vActividad) {
        //Añadimos los atributos de la tabla
        String[] columnasTabla = {"Nombre", "Precio"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);

        //No permitimos el redimensionamiento de las columnas con el raton
        vActividad.jTableCuotaActividad.getTableHeader().setResizingAllowed(false);
        vActividad.jTableCuotaActividad.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        //Fijamos el ancho de las columnas
        vActividad.jTableCuotaActividad.getColumnModel().getColumn(0).setPreferredWidth(70);
        vActividad.jTableCuotaActividad.getColumnModel().getColumn(1).setPreferredWidth(30);

    }

    public void rellenarTablaActividades(ArrayList<Object[]> actividades) {
        Object[] fila = new Object[2];
        for (Object[] actividad : actividades) {
            fila[0] = actividad[0];
            fila[1] = actividad[1];

            modeloTablaActividades.addRow(fila);
        }
    }

    /**
     * Vacia la tabla de Actividades
     */
    public void vaciarTablaActividades() {
        while (modeloTablaActividades.getRowCount() > 0) {
            modeloTablaActividades.removeRow(0);
        }
    }

}
