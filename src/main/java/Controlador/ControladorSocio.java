/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Socio;
import Modelo.SocioDAO;
import Vista.NuevoSocio;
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
 * Clase creada para controlar tanto la insercion como la modificacion como la
 * eliminacion de socios
 *
 * @author kjba2
 */
public class ControladorSocio implements ActionListener {

    private NuevoSocio nSocio;
    private Session sesion;
    private Socio s;
    private boolean nuevoSocio;

    public ControladorSocio(Session sesion) {
        try {
            this.sesion = sesion;
            nuevoSocio = true;
            
            nSocio = new NuevoSocio();
            //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
            nSocio.setLocationRelativeTo(null);
            nSocio.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
            nSocio.setResizable(false);
            addListeners();
            
            //Asignamos los valores a la tabla
            nSocio.jTextFieldNumeroSocio.setText(nuevoCodigo());
            s = new Socio(nSocio.jTextFieldNumeroSocio.getText());
            nSocio.setVisible(true);
        } catch (Exception ex) {
            Logger.getLogger(ControladorSocio.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public ControladorSocio(Session sesion, String codSocio) throws ParseException {
        this.sesion = sesion;
        nuevoSocio = false;

        nSocio = new NuevoSocio();
        //Hacemos el frame Modal, solo podemos usar este frame mientras este abierto
        nSocio.setLocationRelativeTo(null);
        nSocio.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        nSocio.setResizable(false);
        addListeners();

        s = SocioDAO.getSocio(sesion, codSocio);

        //Asignamos los valores a la tabla
        nSocio.jTextFieldNumeroSocio.setText(s.getNumeroSocio());
        nSocio.jTextFieldCorreoSocio.setText(s.getCorreo());
        nSocio.jTextFieldDNISocio.setText(s.getDni());
        nSocio.jTextFieldNombreSocio.setText(s.getNombre());
        nSocio.jTextFieldTelefonoSocio.setText(s.getTelefono());
        nSocio.jComboBoxCategoriaSocio.setSelectedIndex(indiceSocio(s));
        String fNac = s.getFechaNacimiento();
        if (fNac != null) {
            nSocio.jDateChooserFechaNacimientoSocio.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(fNac));
        }
        nSocio.jDateChooserFechaEntradaSocio.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(s.getFechaEntrada()));

        nSocio.setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {

                case "InsertarSocio":
                    boolean insertado = true;

                    //Comprobamos los datos 
                    //Comprobamos el correo
                    String correo = nSocio.jTextFieldCorreoSocio.getText();
                    if (correo.length() != 0 && !UtilControladores.validaEmail(correo)) {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "Correo no valido");
                        break;
                    }
                    s.setCorreo(correo);

                    //Comprobamos el DNI
                    String dni = nSocio.jTextFieldDNISocio.getText();//no null
                    if (nuevoSocio && !dniUnico(dni)) {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "El DNI tiene que ser unico\n"
                                + dni + ": Esta ya insertado");
                        break;
                    }
                    if (!UtilControladores.validarDNI(dni)) {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "DNI no valido");
                        break;
                    }
                    s.setDni(dni);

                    //Comprobamos el nombre
                    if (!UtilControladores.validaNombre(nSocio.jTextFieldNombreSocio.getText())) {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "Falta el nombre");
                        break;
                    }
                    s.setNombre(nSocio.jTextFieldNombreSocio.getText());

                    //Comprobamos el telefono
                    String tlf = nSocio.jTextFieldTelefonoSocio.getText();
                    if (tlf.length() != 0 && !UtilControladores.validarTelefono(tlf)) {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "Telefono no valido");
                        break;
                    }
                    s.setTelefono(tlf);

                    SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
                    //Comprobamos la fecha de nacimiento y convertimos en string 
                    Date fNac = nSocio.jDateChooserFechaNacimientoSocio.getDate();

                    if (fNac != null) {
                        if (UtilControladores.esMayordeEdad(fNac)) {
                            String fechaNacimientoString = formatoFecha.format(fNac);
                            s.setFechaNacimiento(fechaNacimientoString);
                        } else {
                            VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "No es mayor de edad");
                            break;
                        }
                    }
                    //pasamos la fecha de entrada de date a String
                    Date fEntrada = nSocio.jDateChooserFechaEntradaSocio.getDate();

                    if (fEntrada != null) {
                        String fechaEntradaString = formatoFecha.format(fEntrada);
                        s.setFechaEntrada(fechaEntradaString);
                    } else {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "Fecha de Entrada Nula");
                        break;
                    }

                    //Controlamos la categoria
                    if (getCategoria() == 'Z') {
                        VistaMensaje.mostrarMensajeDeError(nSocio, "Error al insertar", "No ha seleccionado ninguna categoria");
                        break;
                    }
                    s.setCategoria(getCategoria());

                    //Insertamos el Socio
                    try {
                        SocioDAO.altaSocio(sesion, s);
                    } catch (Exception ex) {
                        insertado = false;
                        Vista.VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Insertar-Actualizar\n" + ex.getMessage());
                    }

                    nSocio.dispose();
                    if (insertado) {
                        VistaMensaje.mostrarMensajeDeInformacion(null, "", "Se ha insertado correctamente");
                    }
                    break;

                case "Cancelar":
                    if (VistaMensaje.mostrarPregunta(nSocio, "Advertencia", "¿Esta seguro que desea cancelar?") == 0) {
                        nSocio.dispose();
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
        char[] codigo = SocioDAO.codigoMasAlto(sesion).toCharArray();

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

        ArrayList<String> a = SocioDAO.getDNISocios(sesion);

        for (String n : a) {
            if (dni.equals(n)) {
                return false;
            }
        }
        return true;
    }

    public void addListeners() {
        nSocio.jButtonInsertarSocio.addActionListener(this);
        nSocio.jButtonCancelarSocio.addActionListener(this);
    }

    private int indiceSocio(Socio s) {

        switch (s.getCategoria()) {
            case 'A':
                return 1;
            case 'B':
                return 2;
            case 'C':
                return 3;
            case 'D':
                return 4;
            case 'E':
                return 5;
            default:
                return -1;

        }

    }

    private char getCategoria() {
        switch (nSocio.jComboBoxCategoriaSocio.getSelectedIndex()) {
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
