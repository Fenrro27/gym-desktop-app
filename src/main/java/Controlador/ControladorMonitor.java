/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Monitor;
import Modelo.MonitorDAO;
import Vista.NuevoMonitor;
import Vista.VistaMensaje;
import java.awt.Dialog;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.hibernate.Session;

/**
 *
 * @author kjba2
 */
public class ControladorMonitor implements ActionListener {

    private NuevoMonitor nMonitor;
    private Session sesion;
    private Monitor m;
    private boolean nuevoMonitor;

    public ControladorMonitor(Session sesion) {
        try {
            this.sesion = sesion;
            nuevoMonitor = true;
            
            //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
            nMonitor = new NuevoMonitor();
            nMonitor.setLocationRelativeTo(null);
            nMonitor.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
            nMonitor.setResizable(false);
            addListeners();
            
            //Asignamos los valores a la tabla
            nMonitor.jTextFieldCodigoMonitor.setText(nuevoCodigo());
            m = new Monitor(nMonitor.jTextFieldCodigoMonitor.getText());
            nMonitor.setVisible(true);
        } catch (Exception ex) {
            Logger.getLogger(ControladorMonitor.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public ControladorMonitor(Session sesion, String codMonitor) throws ParseException {
        this.sesion = sesion;
        nuevoMonitor = false;

        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        nMonitor = new NuevoMonitor();
        nMonitor.setLocationRelativeTo(null);
        nMonitor.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        nMonitor.setResizable(false);
        addListeners();

        m = MonitorDAO.getMonitor(sesion, codMonitor);

        //Asignamos los valores a la tabla
        nMonitor.jTextFieldCodigoMonitor.setText(m.getCodMonitor());//no null
        nMonitor.jTextFieldCorreoMonitor.setText(m.getCorreo());
        nMonitor.jTextFieldDNIMonitor.setText(m.getDni());//no null
        nMonitor.jTextFieldNickMonitor.setText(m.getNick());
        nMonitor.jTextFieldNombreMonitor.setText(m.getNombre());//no null
        nMonitor.jTextFieldTelefonoMonitor.setText(m.getTelefono());

        nMonitor.jDateChooserFechaEntradaMonitor.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(m.getFechaEntrada()));//no null

        nMonitor.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {

                case "InsertarMonitor":

                    boolean insertado = true;

                    //comprobamos los datos
                    //Comprobamos el correo
                    String correo = nMonitor.jTextFieldCorreoMonitor.getText();
                    if (correo.length() != 0 && !UtilControladores.validaEmail(correo)) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "Correo no valido");
                        break;
                    }
                    m.setCorreo(correo);

                    //Comprobamos el nombre
                    if (!UtilControladores.validaNombre(nMonitor.jTextFieldNombreMonitor.getText())) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "Falta el nombre");
                        break;
                    }
                    m.setNombre(nMonitor.jTextFieldNombreMonitor.getText());

                    //Comprobamos el DNI
                    String dni = nMonitor.jTextFieldDNIMonitor.getText();
                    if (nuevoMonitor && !dniUnico(dni)) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "El DNI tiene que ser unico\n"
                                + dni + ": Esta ya insertado");
                        break;
                    }
                    if (!UtilControladores.validarDNI(dni)) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "DNI no valido");
                        break;
                    }
                    m.setDni(nMonitor.jTextFieldDNIMonitor.getText());

                    //Comprobamos el Nick si esta
                    String nick = nMonitor.jTextFieldNickMonitor.getText();
                    if (nick.length() != 0 && !UtilControladores.validaNick(nick)) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "Nick no valido, excede los caracteres");
                        break;
                    }

                    m.setNick(nick);

                    //Comprobamos el telefono si esta
                    String tlf = nMonitor.jTextFieldTelefonoMonitor.getText();
                    if (tlf.length() != 0 && !UtilControladores.validarTelefono(tlf)) {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "Telefono no valido");
                        break;
                    }
                    m.setTelefono(tlf);

                    //pasamos una fecha de date a String
                    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
                    Date fechaChooser = nMonitor.jDateChooserFechaEntradaMonitor.getDate();

                    if (fechaChooser != null) {
                        String fechaString = formatoFecha.format(fechaChooser);
                        m.setFechaEntrada(fechaString);
                    } else {
                        VistaMensaje.mostrarMensajeDeError(nMonitor, "Error al insertar", "Fecha Nula");
                        break;
                    }

                    //Insertamos el Monitor
                    try {
                        MonitorDAO.insertaActualizaMonitor(sesion, m);
                    } catch (Exception ex) {
                        insertado = false;
                        Vista.VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Insertar-Actualizar\n" + ex.getMessage());
                    }

                    nMonitor.dispose();
                    if (insertado) {
                        VistaMensaje.mostrarMensajeDeInformacion(null, "", "Se ha insertado correctamente");
                    }
                    break;

                case "CancelarMonitor":
                    if (VistaMensaje.mostrarPregunta(nMonitor, "Advertencia", "¿Esta seguro que desea cancelar?") == 0) {
                        nMonitor.dispose();
                    }
                    break;
                default:
                    Vista.VistaMensaje.mostrarMensajeDeError(null, "Funcion no Implementada", "Error: Funcion no implementada en el programa");

            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }
    }

    /**
     * Suponiendo q el codigo siempre van a ser 4 caracteres
     *
     * @return
     */
    private String nuevoCodigo() throws Exception{
        String res, codMasAlto;
        char[] codigo = MonitorDAO.codigoMasAlto(sesion).toCharArray();

        if (codigo[3] == 9) {
            codigo[3] = 0;
            if (codigo[2] == 9) {
                codigo[2] = 0;
                codigo[1]++;
            } else {
                codigo[2]++;
            }
        } else {
            codigo[3]++;
        }
        res = "" + codigo[0] + codigo[1] + codigo[2] + codigo[3];
        return res;
    }

    /**
     * Devuelve false si el dni ya existe
     *
     * @param dni
     * @return
     */
    private boolean dniUnico(String dni) throws Exception{

        ArrayList<String> a = MonitorDAO.getDNIMonitores(sesion);

        for (String n : a) {
            if (dni.equals(n)) {
                return false;
            }
        }
        return true;
    }

    private void addListeners() {
        nMonitor.jButtonInsertarMonitor.addActionListener(this);
        nMonitor.jButtonCancelarMonitor.addActionListener(this);
    }

}
