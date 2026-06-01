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
import Modelo.SocioDAO;
import Vista.*;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.util.ArrayList;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author fenrro
 */
public class ControladorPrincipal implements ActionListener {

    private Session sesion;
    private Transaction tr;
    private SessionFactory sf;
    private VistaPrincipal vPrincipal = new VistaPrincipal();

    private panelVacio pVacio;
    private VistaSocio vSocio;
    private VistaMonitor vMonitor;
    private VistaActividad vActividad;

    private UtilTablasMonitor uTablasM;
    private UtilTablasSocio uTablasS;
    private UtilTablasActividades uTablasA;

    //Controladores de Monitor y Socio para los jDialog
    ControladorMonitor cNuevoMonitor;
    ControladorSocio cNuevoSocio;
    ControladorActividadSocio cActividadSocio;

    //Controladores extra
    ControladorActualizarCatSocio cActualizarCatSocio;

    public ControladorPrincipal(SessionFactory sf) {
        this.sf = sf;
        sesion = sf.openSession();

        pVacio = new panelVacio();
        vSocio = new VistaSocio();
        vMonitor = new VistaMonitor();
        vActividad = new VistaActividad();

        vPrincipal.setLocationRelativeTo(null);

        //añadimos los paneles al layout
        vPrincipal.getContentPane().setLayout(new CardLayout());
        vPrincipal.add(pVacio);
        vPrincipal.add(vSocio);
        vPrincipal.add(vMonitor);
        vPrincipal.add(vActividad);

        //inicializamos las tablas
        uTablasM = new UtilTablasMonitor(vMonitor);
        uTablasS = new UtilTablasSocio(vSocio);
        uTablasA = new UtilTablasActividades(vActividad);

        addListeners();
        cambioPanel('v');

    }

    /**
     * Metodo que sirve para realizar acciones cuando se recibe un estimulo del
     * frame
     *
     * @param e parametro pasado por el propio frame
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            switch (e.getActionCommand()) {
                case "Salir de la aplicacion":

                    if (sesion != null && sesion.isOpen()) {
                        sesion.close();
                        System.out.println("\33[31mSesion cerrada\u001B[0m");
                    }
                    vPrincipal.dispose();//cerramos el frame
                    System.exit(0);
                    break;

                case "Gestion de Monitores":
                    reloadMonitores();
                    break;
                case "Gestion de Socios":
                    reloadSocios();
                    break;
                case "Volver al inicio":
                    cambioPanel('v');
                    break;
                case "Cuota de Socio":
//PorConfirmarFuncion---------------------------------------------------------------------------------
                    break;
                case "Informacion":
                    VistaMensaje.mostrarMensajeDeInformacion(null, "Informacion del programa", "DDSI 2023/2024\nKevin Jesús Banda Azogil");
                    break;
                case "Nuevo Monitor":

                    nuevoMonitor();
                    break;
                case "Baja de Monitor":
                    bajaMonitor();
                    break;
                case "Actualizacion de Monitor":
                    actualizaMonitor();
                    break;
                case "Gestion Actividades":
                    reloadActividades();
                    break;
                case "Baja de Socio":
                    bajaSocio();
                    break;
                case "Actualizacion de Socio":
                    actualizaSocio();
                    break;
                case "Nuevo Socio":
                    nuevoSocio();
                    break;
                case "Gestionar Actividades del Socio":
                    gestionActividadesSocio();
                    break;
                case "Actualizar Categoria de un Socio":
                    sesion = sf.openSession();

                    try {
                        cActualizarCatSocio = new ControladorActualizarCatSocio(sesion);

                    } catch (Exception ex) {
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Gestion de Socio\n" + ex.getMessage());
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }
                    reloadSociosSinCambio();
                    break;
                case "Cuota Socio":
                    sesion = sf.openSession();

                    try {
                        ControladorCuotaSocio c = new ControladorCuotaSocio(sesion);

                    } catch (Exception ex) {
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Gestion de Socio\n" + ex.getMessage());
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }

                    break;
                case "Actualizacion de Categorias":
                    sesion = sf.openSession();

                    try {
                        ActividadExamen act = new ActividadExamen(sesion);

                    } catch (Exception ex) {
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Actualizacion de todas las categorias\n"
                                + "(Examen)\n" + ex.getMessage());
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }
                    break;

                case "Cuota de Actividad":
                    sesion = sf.openSession();

                    try {
                        ActividadExamen2 act2 = new ActividadExamen2(sesion);

                    } catch (Exception ex) {
                        VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Cuota de Actividad"
                                + "\n(Examen)\n" + ex.getMessage());
                    } finally {
                        if (sesion != null && sesion.isOpen()) {
                            sesion.close();
                        }
                    }
                    break;
                default:
                    VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "Funcion aun no implementada");
            }
        } catch (Exception ex) {
            VistaMensaje.mostrarMensajeDeError(null, "Error", ex.getMessage());
        }

    }

    /**
     * Prepara el programa para recibir estimulos de los botones que invoca
     */
    private void addListeners() {
        vPrincipal.salirAPP.addActionListener(this); //Salir de la aplicacion, boton de salir de la app
        vPrincipal.gestionMonitoresDesplegable.addActionListener(this);//Gestion de Monitores, llama a gestion monitores
        vPrincipal.gestionSociosDesplegable.addActionListener(this);//Gestion de Socios,llama a gestion socios
        vPrincipal.gestionActividadesDesplegable.addActionListener(this);//Gestion Actividades
        vPrincipal.jMenuItemCuotaSocio.addActionListener(this);//Cuota de Socio,llama a la cuota del socio
        vPrincipal.jMenuIPanelVacio.addActionListener(this);//Volver al inicio, llama al panel vacio
        vPrincipal.jMenuIInformacion.addActionListener(this);//Informacion, llama a una pestaña con informacion
        //Añadimos las funciones de VistaSocio
        vSocio.jButtonBajaSocio.addActionListener(this);//Baja de Socio
        vSocio.jButtonActualizarSocio.addActionListener(this);//Actualizacion de Socio
        vSocio.jButtonNuevoSocio.addActionListener(this);//Nuevo Socio
        vSocio.jButtonGestionarActividadesSocio.addActionListener(this);
        //Añadimos las funciones de VistaMonitor
        vMonitor.jButtonActualizarMonitor.addActionListener(this);//Actualizacion de Monitor
        vMonitor.jButtonBajaMonitor.addActionListener(this);//Baja de Monitor
        vMonitor.jButtonNuevoMonitor.addActionListener(this);//Nuevo Monitor
        //Funciones de demas metodos del programa llamados desde este controlador
        vPrincipal.jMenuItemActualizarCatSocio.addActionListener(this);
        vPrincipal.jMenuItemActuCat.addActionListener(this);
        vPrincipal.jMenuItemCuotaActividad.addActionListener(this);

    }

    /**
     * Metodo que cambia el panel contenido de VistaPrincipal Siendo V para
     * vacio, S para socio y M para monitor
     *
     * @param opc panel al que vamos a cambiar en funcion de lo que queramos
     */
    public void cambioPanel(char opc) {

        vPrincipal.setVisible(true);
        vPrincipal.panelContenido.setVisible(false);//importante para no tener dos paneles al mismo tiempo
        //preparamos el panel Vacio inicial
        switch (opc) {
            case 'a':
            case 'A':
                pVacio.setVisible(false);
                vSocio.setVisible(false);
                vMonitor.setVisible(false);
                vActividad.setVisible(true);
                break;
            case 'v':
            case 'V':
                pVacio.setVisible(true);
                vSocio.setVisible(false);
                vMonitor.setVisible(false);
                vActividad.setVisible(false);
                break;
            case 's':
            case 'S':
                pVacio.setVisible(false);
                vSocio.setVisible(true);
                vMonitor.setVisible(false);
                vActividad.setVisible(false);
                break;
            case 'm':
            case 'M':
                pVacio.setVisible(false);
                vSocio.setVisible(false);
                vMonitor.setVisible(true);
                vActividad.setVisible(false);
                break;
        }
        vPrincipal.repaint();
        vPrincipal.revalidate();

    }

    /**
     * Metodo creado para obtener la lista de monitores que esta cargada en la
     * base de datos usando HQL
     *
     * @return Devuelve una lista de monitores
     * @throws Exception Lanza excepciones
     */
    private ArrayList<Monitor> pideMonitores() throws Exception {
        ArrayList<Monitor> lMonitores = MonitorDAO.listaMonitorHQL(sesion);
        return lMonitores;
    }

    /**
     * Metodo creado para obtener la lista de socios que esta cargada en la base
     * de datos usando SQL
     *
     * @return Devuelve una lista de socios
     * @throws Exception Lanza excepciones
     */
    private ArrayList<Socio> pideSocios() throws Exception {
        ArrayList<Socio> lSocios = SocioDAO.listaSociosSQL(sesion);
        return lSocios;
    }

    /**
     * Metodo creado para obtener la lista de Actividades que esta cargada en la
     * base de datos usando consultas nativas
     *
     * @return Devuelve una lista de Actividades
     * @throws Exception Lanza excepciones
     */
    private ArrayList<Actividad> pideActividades() throws Exception {
        ArrayList<Actividad> lActividades = ActividadDAO.listaActividadNombrada(sesion);
        return lActividades;
    }

    //Recarga de las vistas---------------------------------------------------------------
    private void reloadMonitores() throws Exception {
        cambioPanel('m');
        uTablasM.dibujarTablaMonitores(vMonitor);
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            ArrayList<Monitor> lMonitores = pideMonitores();
            uTablasM.vaciarTablaMonitores();
            uTablasM.rellenarTablaMonitores(lMonitores);
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Gestion de Monitores\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void reloadSocios() throws Exception {
        cambioPanel('s');
        vSocio.jTextFieldBusquedaSocio.setText("");
        uTablasS.dibujarTablaSocio(vSocio);
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            ArrayList<Socio> lSocios = pideSocios();
            uTablasS.vaciarTablaSocios();
            uTablasS.rellenarTablaSocio(lSocios);
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Socios\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void reloadSociosSinCambio() throws Exception {
        vSocio.jTextFieldBusquedaSocio.setText("");
        uTablasS.dibujarTablaSocio(vSocio);
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            ArrayList<Socio> lSocios = pideSocios();
            uTablasS.vaciarTablaSocios();
            uTablasS.rellenarTablaSocio(lSocios);
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Socios\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

    private void reloadActividades() throws Exception {
        cambioPanel('a');
        uTablasA.dibujarTablaActividades(vActividad);
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            ArrayList<Actividad> lActividades = pideActividades();
            uTablasA.vaciarTablaActividades();
            uTablasA.rellenarTablaActividades(lActividades);
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "Error", "Error en Gestion de Monitores\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }

    }

    //Metodos del menu--------------------------------------------------------------------------------------
    private void nuevoMonitor() throws Exception {
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {

            cNuevoMonitor = new ControladorMonitor(sesion);

            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Monitor\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadMonitores();
    }

    private void bajaMonitor() throws Exception {
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            int cMonitor = vMonitor.jTableMonitores.getSelectedRow();
            if (cMonitor == -1) {
                VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna fila");
            } else {

                String codMonitor = (String) vMonitor.jTableMonitores.getValueAt(cMonitor, 0);
                if (VistaMensaje.mostrarPregunta(pVacio, "Advertencia", "Esta seguro que desea eliminar a\n" + vMonitor.jTableMonitores.getValueAt(cMonitor, 1)) == 0) {
                    MonitorDAO.bajaMonitor(sesion, codMonitor);
                }
            }
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Monitor\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadMonitores();
    }

    private void actualizaMonitor() throws Exception {
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            int cMonitor = vMonitor.jTableMonitores.getSelectedRow();
            if (cMonitor == -1) {
                VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna fila");
            } else {
                String codMonitor = (String) vMonitor.jTableMonitores.getValueAt(cMonitor, 0);
                cNuevoMonitor = new ControladorMonitor(sesion, codMonitor);
            }
            tr.commit();
        } catch (ParseException ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Monitor\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadMonitores();
    }

    private void bajaSocio() throws Exception {
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            int cSocio = vSocio.jTableSocios.getSelectedRow();
            if (cSocio == -1) {
                VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna fila");
            } else {

                String codSocio = (String) vSocio.jTableSocios.getValueAt(cSocio, 0);
                if (VistaMensaje.mostrarPregunta(pVacio, "Advertencia", "Esta seguro que desea eliminar a\n" + vSocio.jTableSocios.getValueAt(cSocio, 1)) == 0) {
                    SocioDAO.bajaSocio(sesion, codSocio);
                }
            }
            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Socios\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadSocios();
    }

    private void actualizaSocio() throws Exception {

        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {
            int cSocio = vSocio.jTableSocios.getSelectedRow();
            if (cSocio == -1) {
                VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna fila");
            } else {
                String codSocio = (String) vSocio.jTableSocios.getValueAt(cSocio, 0);
                cNuevoSocio = new ControladorSocio(sesion, codSocio);
            }
            tr.commit();
        } catch (ParseException ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Socio\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadSocios();
    }

    private void nuevoSocio() throws Exception {
        sesion = sf.openSession();
        tr = sesion.beginTransaction();
        try {

            cNuevoSocio = new ControladorSocio(sesion);

            tr.commit();
        } catch (Exception ex) {
            tr.rollback();
            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Socio\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
        reloadSocios();
    }

    private void gestionActividadesSocio() throws Exception {

        sesion = sf.openSession();
        try {

            int cSocio = vSocio.jTableSocios.getSelectedRow();
            if (cSocio == -1) {
                VistaMensaje.mostrarMensajeDeAdvertencia(null, "Advertencia", "No ha seleccionado ninguna fila");
            } else {
                String codSocio = (String) vSocio.jTableSocios.getValueAt(cSocio, 0);

                cActividadSocio = new ControladorActividadSocio(sesion, codSocio);
            }

        } catch (Exception ex) {

            VistaMensaje.mostrarMensajeDeError(null, "error", "Error en Gestion de Actividades del Socio\n" + ex.getMessage());
        } finally {
            if (sesion != null && sesion.isOpen()) {
                sesion.close();
            }
        }
    }

}
