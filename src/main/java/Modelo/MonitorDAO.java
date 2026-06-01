/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 *
 * @author fenrro
 */
public class MonitorDAO {

    /**
     * Devuelve la lista de monitores de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Monitor> listaMonitorHQL(Session sesion) {

        Query consulta = sesion.createQuery("SELECT m FROM Monitor m", Monitor.class);
        ArrayList<Monitor> m = (ArrayList<Monitor>) consulta.list();
        return m;
    }

    /**
     * devuelve el monitor responsable de una actividad
     * @param sesion
     * @param actividad
     * @return 
     */
    public static Monitor monitorResponsable(Session sesion, String actividad) {
        Query consulta = sesion.createNativeQuery("SELECT * FROM MONITOR WHERE codMonitor=:mon", Monitor.class);
        consulta.setParameter("mon", ActividadDAO.idMonitorResponsable(sesion, actividad));
        Monitor m = (Monitor) consulta.getSingleResult();

        return m;
    }

    /**
     * devuelve un monitor en relacion con su codMonitor
     * @param sesion
     * @param codMonitor
     * @return 
     */
    public static Monitor getMonitor(Session sesion, String codMonitor) {
        Query consulta = sesion.createNativeQuery("SELECT * FROM MONITOR WHERE codMonitor=:mon", Monitor.class);
        consulta.setParameter("mon", codMonitor);
        Monitor m = (Monitor) consulta.getSingleResult();

        return m;
    }

    /**
     * Metodo que devuelve el valor mas alto de codMonitor
     *
     * @param sesion
     * @return
     */
    public static String codigoMasAlto(Session sesion) {
        Query consulta = sesion.createNativeQuery("SELECT MAX(codMonitor) FROM MONITOR");
        return (String) consulta.getSingleResult();

    }

    /**
     * inserta/actualiza un monmitor en la bd 
     * @param sesion
     * @param monitor
     * @throws Exception 
     */
    public static void insertaActualizaMonitor(Session sesion, Monitor monitor) throws Exception {
        sesion.saveOrUpdate(monitor);
    }

    /**
     * elimina un monitor de la bd
     * @param sesion
     * @param codMonitor
     * @throws Exception 
     */
    public static void bajaMonitor(Session sesion, String codMonitor) throws Exception {
        Query consulta = sesion.createNativeQuery("SELECT * FROM MONITOR WHERE codMonitor=:mon", Monitor.class);
        consulta.setParameter("mon", codMonitor);
        sesion.delete((Monitor) consulta.getSingleResult());
    }

    /**
     * Devuelve una listan con el DNI del los monitores de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<String> getDNIMonitores(Session sesion) {
        Query consulta = sesion.createNativeQuery("SELECT dni FROM MONITOR");
        ArrayList<String> m = (ArrayList<String>) consulta.list();
        return m;
    }

}
