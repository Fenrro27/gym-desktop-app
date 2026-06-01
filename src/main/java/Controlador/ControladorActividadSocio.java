/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Modelo.ActividadDAO;
import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.VistaActividadesSocio;
import Vista.VistaMensaje;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author kjba2
 */
public class ControladorActividadSocio implements KeyListener, ActionListener {

    private DefaultTableModel modeloTablaActividadesInscritas;
    private DefaultTableModel modeloTablaActividadesNoInscritas;
    private VistaActividadesSocio vActividadS;
    private TableRowSorter<DefaultTableModel> trni;
    private Session sesion;
    private Transaction tr;
    private Socio socio;

    public ControladorActividadSocio(Session sesion, String codSocio) {
        try {
            this.sesion = sesion;
            this.vActividadS = new VistaActividadesSocio();
            socio = SocioDAO.getSocio(sesion, codSocio);

            vActividadS.jTextFieldIDSocio.setText(codSocio);
            vActividadS.jTextFieldSocio.setText(socio.getNombre());

            modeloTablaActividadesInscritas = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int colum) {
                    return false;
                }
            };
            vActividadS.jTableActividadesInscritas.setModel(modeloTablaActividadesInscritas);

            modeloTablaActividadesNoInscritas = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int colum) {
                    return false;
                }
            };
            vActividadS.jTableActividadesNoInscritas.setModel(modeloTablaActividadesNoInscritas);

            //impedimos que se puedan seleccionar elementos de ambas tablas
            //vActividadS.jTableActividadesInscritas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);//hacemos solo una fila seleccionable
            vActividadS.jTableActividadesInscritas.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

                @Override
                public void valueChanged(ListSelectionEvent e) {
                    vActividadS.jTableActividadesNoInscritas.clearSelection();
                }
            });

            //vActividadS.jTableActividadesNoInscritas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);//hacemos solo una fila seleccionable
            vActividadS.jTableActividadesNoInscritas.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

                @Override
                public void valueChanged(ListSelectionEvent e) {
                    vActividadS.jTableActividadesInscritas.clearSelection();
                }
            });

            //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
            vActividadS.setLocationRelativeTo(null);
            vActividadS.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
            vActividadS.setResizable(false);
            addListeners();

            dibujarTablaActividades();
            rellenarTablas(getActividadesInscritas(), getActividadesNoInscritas());

            vActividadS.setVisible(true);
        } catch (Exception ex) {
            Logger.getLogger(ControladorActividadSocio.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public void dibujarTablaActividades() {
        //Añadimos los atributos de la tabla
        String[] columnasTabla = {"idActividad", "Nombre", "Descripcion", "Precio Base Mes", "Monitor Responsable"};
        modeloTablaActividadesInscritas.setColumnIdentifiers(columnasTabla);
        modeloTablaActividadesNoInscritas.setColumnIdentifiers(columnasTabla);

        //-------Actividades Inscritas-----------------------------------------------------------
        //No permitimos el redimensionamiento de las columnas con el raton
        vActividadS.jTableActividadesInscritas.getTableHeader().setResizingAllowed(false);
        vActividadS.jTableActividadesInscritas.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        //Fijamos el ancho de las columnas
        vActividadS.jTableActividadesInscritas.getColumnModel().getColumn(0).setPreferredWidth(30);
        vActividadS.jTableActividadesInscritas.getColumnModel().getColumn(1).setPreferredWidth(70);
        vActividadS.jTableActividadesInscritas.getColumnModel().getColumn(2).setPreferredWidth(300);
        vActividadS.jTableActividadesInscritas.getColumnModel().getColumn(3).setPreferredWidth(60);
        vActividadS.jTableActividadesInscritas.getColumnModel().getColumn(4).setPreferredWidth(210);

        //-------Actividades Inscritas-----------------------------------------------------------
        //No permitimos el redimensionamiento de las columnas con el raton
        vActividadS.jTableActividadesNoInscritas.getTableHeader().setResizingAllowed(false);
        vActividadS.jTableActividadesNoInscritas.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        //Fijamos el ancho de las columnas
        vActividadS.jTableActividadesNoInscritas.getColumnModel().getColumn(0).setPreferredWidth(30);
        vActividadS.jTableActividadesNoInscritas.getColumnModel().getColumn(1).setPreferredWidth(70);
        vActividadS.jTableActividadesNoInscritas.getColumnModel().getColumn(2).setPreferredWidth(300);
        vActividadS.jTableActividadesNoInscritas.getColumnModel().getColumn(3).setPreferredWidth(60);
        vActividadS.jTableActividadesNoInscritas.getColumnModel().getColumn(4).setPreferredWidth(210);

        //Filtro para las actividades no inscritas
        trni = new TableRowSorter<>(modeloTablaActividadesNoInscritas);
        vActividadS.jTableActividadesNoInscritas.setRowSorter(trni);

    }

    public void rellenarTablas(ArrayList<Actividad> actividadesInscritas, ArrayList<Actividad> actividadesNoInscritas) {
        //Rellenamos la tabla de Actividades Inscritas
        Object[] fila = new Object[5];
        for (Actividad actividad : actividadesInscritas) {
            fila[0] = actividad.getIdActividad();
            fila[1] = actividad.getNombre();
            fila[2] = actividad.getDescripcion();
            fila[3] = actividad.getPrecioBaseMes();
            fila[4] = actividad.getMonitorResponsable().getNombre();

            modeloTablaActividadesInscritas.addRow(fila);
        }

        fila = new Object[5];
        for (Actividad actividad : actividadesNoInscritas) {
            fila[0] = actividad.getIdActividad();
            fila[1] = actividad.getNombre();
            fila[2] = actividad.getDescripcion();
            fila[3] = actividad.getPrecioBaseMes();
            fila[4] = actividad.getMonitorResponsable().getNombre();

            modeloTablaActividadesNoInscritas.addRow(fila);
        }

    }

    public void vaciarTablas() {
        while (modeloTablaActividadesInscritas.getRowCount() > 0) {
            modeloTablaActividadesInscritas.removeRow(0);
        }
        while (modeloTablaActividadesNoInscritas.getRowCount() > 0) {
            modeloTablaActividadesNoInscritas.removeRow(0);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
        int indice = vActividadS.jComboBoxSocioActividad.getSelectedIndex() - 1;
        if (indice == -1) {
            trni.setRowFilter(RowFilter.regexFilter(vActividadS.jTextFieldBusqueda.getText()));
        } else {
            trni.setRowFilter(RowFilter.regexFilter(vActividadS.jTextFieldBusqueda.getText(), indice));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {

                case "Dar de Alta en Actividad":
                    tr = sesion.beginTransaction();
                    try {
                        int cActividadNI = vActividadS.jTableActividadesNoInscritas.getSelectedRow();
                        if (cActividadNI == -1) {
                            VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna actividad\ndisponible para inscribirse");
                            tr.commit();
                            break;
                        } else {
                            String codActividad = (String) vActividadS.jTableActividadesNoInscritas.getValueAt(cActividadNI, 0);
                            ActividadDAO.altaActividadSocio(sesion, codActividad, socio);
                        }
                        tr.commit();
                        VistaMensaje.mostrarMensajeDeInformacion(vActividadS, "Exito", "Se ha insertado correctamente");
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error al Dar de Alta en Actividad\n" + ex.getMessage());
                    }

                    actualizarTablas();
                    break;
                case "Dar de Baja en Actividad":

                    tr = sesion.beginTransaction();
                    try {
                        int cActividadI = vActividadS.jTableActividadesInscritas.getSelectedRow();
                        if (cActividadI == -1) {
                            VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna actividad en la\nque este matriculado para darse de baja");
                            tr.commit();
                            break;
                        } else {
                            String codActividad = (String) vActividadS.jTableActividadesInscritas.getValueAt(cActividadI, 0);
                            ActividadDAO.bajaActividadSocio(sesion, codActividad, socio);
                        }
                        tr.commit();
                        VistaMensaje.mostrarMensajeDeInformacion(vActividadS, "Exito", "Se ha dado de baja correctamente");
                    } catch (Exception ex) {
                        tr.rollback();
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error al Dar de Alta en Actividad\n" + ex.getMessage());
                    }
                    actualizarTablas();
                    break;
                case "Cerrar":
                    if (VistaMensaje.mostrarPregunta(vActividadS, "Advertencia", "¿Esta seguro que desea salir?") == 0) {
                        vActividadS.dispose();
                    }
                    break;
                case "CambioSeleccion"://Reiniciamos la busqueda si cambiamos de item
                    vActividadS.jTextFieldBusqueda.setText("");
                    trni.setRowFilter(RowFilter.regexFilter(vActividadS.jTextFieldBusqueda.getText()));

                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(null, "Funcion no Implementada", "Error: Funcion no implementada en el programa");
            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }

    }

    private void addListeners() {

        vActividadS.jButtonCerrar.addActionListener(this);
        vActividadS.jButtonDarAlta.addActionListener(this);
        vActividadS.jButtonDarBaja.addActionListener(this);
        vActividadS.jComboBoxSocioActividad.addActionListener(this);

        vActividadS.jTextFieldBusqueda.addKeyListener(this);

    }

    private void actualizarTablas() throws Exception {
        vaciarTablas();
        vActividadS.jTextFieldBusqueda.setText("");
        trni.setRowFilter(RowFilter.regexFilter(vActividadS.jTextFieldBusqueda.getText()));
        rellenarTablas(getActividadesInscritas(), getActividadesNoInscritas());
    }

    private ArrayList<Actividad> getActividadesInscritas() throws Exception {

        return ActividadDAO.listaActividadesSocio(sesion, socio.getNumeroSocio());
    }

    private ArrayList<Actividad> getActividadesNoInscritas() throws Exception {
        //No es asi esto
        return ActividadDAO.listaActividadesNoInscriptasSocio(sesion, socio.getNumeroSocio());
    }
}
