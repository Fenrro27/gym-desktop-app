/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.ActualizacionCategorias;
import Vista.VistaMensaje;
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
public class ActividadExamen implements ActionListener {

    private ActualizacionCategorias aCat;
    private Session sesion;
    private Transaction tr;
    private ArrayList<Socio> socioCat;
    private DefaultTableModel modeloTablaActividades;

    public ActividadExamen(Session sesion) {
        this.sesion = sesion;
        aCat = new ActualizacionCategorias();
        modeloTablaActividades = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int colum) {
                return false;
            }
        };
        aCat.jTableSociosCategoria.setModel(modeloTablaActividades);

        dibujarTabla(aCat);

        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        aCat.setLocationRelativeTo(null);
        aCat.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        aCat.setResizable(false);
        addListeners();

        reload();
        aCat.setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {
                case "Subir":
                    if (VistaMensaje.mostrarPregunta(aCat, "Atencion", "¿Seguro que desea incrementar la categoria a todos los socios?") != 0) {
                        break;
                    }

                    tr = sesion.beginTransaction();
                    try {
                        for (int i = 0; i < socioCat.size(); i++) {

                            switch (socioCat.get(i).getCategoria()) {

                                case 'B':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "A");
                                    break;
                                case 'C':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "B");
                                    break;
                                case 'D':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "C");
                                    break;
                                case 'E':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "D");
                                    break;
                            }

                        }
                        tr.commit();
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error al ver la cuota\n" + ex.getMessage());
                    }

                    reload();
                    break;
                case "Bajar":
                    if (VistaMensaje.mostrarPregunta(aCat, "Atencion", "¿Seguro que desea decrementar la categoria a todos los socios?") != 0) {
                        break;
                    }
                    tr = sesion.beginTransaction();
                    try {

                        for (int i = 0; i < socioCat.size(); i++) {

                            switch (socioCat.get(i).getCategoria()) {

                                case 'A':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "B");
                                    break;
                                case 'B':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "C");
                                    break;
                                case 'C':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "D");
                                    break;
                                case 'D':
                                    SocioDAO.actualizarCatSocio(sesion, socioCat.get(i).getNumeroSocio(), "E");
                                    break;

                            }

                        }

                        tr.commit();
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error al ver la cuota\n" + ex.getMessage());
                    }

                    reload();
                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(null, "Funcion no Implementada", "Error: Funcion no implementada en el programa");

            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }
    }

    public void addListeners() {
        aCat.jButtonSubir.addActionListener(this);
        aCat.jButtonBajar.addActionListener(this);
    }

    public void dibujarTabla(ActualizacionCategorias aCat) {
        //Añadimos los atributos de la tabla
        String[] columnasTabla = {"Nombre", "DNI", "Categoria"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);

        //No permitimos el redimensionamiento de las columnas con el raton
        aCat.jTableSociosCategoria.getTableHeader().setResizingAllowed(false);
        aCat.jTableSociosCategoria.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        //Fijamos el ancho de las columnas
        aCat.jTableSociosCategoria.getColumnModel().getColumn(0).setPreferredWidth(50);
        aCat.jTableSociosCategoria.getColumnModel().getColumn(1).setPreferredWidth(30);
        aCat.jTableSociosCategoria.getColumnModel().getColumn(2).setPreferredWidth(20);

    }

    public void rellenarTablaActividades(ArrayList<Socio> soc) {
        Object[] fila = new Object[3];
        for (Socio s : soc) {
            fila[0] = s.getNombre();
            fila[1] = s.getDni();
            fila[2] = s.getCategoria();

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

    public void reload() {

        tr = sesion.beginTransaction();
        try {
            socioCat = SocioDAO.listaSociosNombrada(sesion);
            vaciarTablaActividades();
            rellenarTablaActividades(socioCat);

            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "Error", "Error al ver la cuota\n" + ex.getMessage());
        }
    }

}
