/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 *
 * @author fenrro
 */
public class ActividadDAO {

    /**
     * devuelve una lista con las actibidades de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Actividad> listaActividadHQL(Session sesion) {

        Query consulta = sesion.createQuery("SELECT m FROM Actividad m", Actividad.class);
        ArrayList<Actividad> act = (ArrayList<Actividad>) consulta.list();
        return act;
    }

    /**
     * Devuelve una lista con las actividades de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Actividad> listaActividadNombrada(Session sesion) {
        Query consulta = sesion.createNamedQuery("Actividad.findAll", Actividad.class);
        ArrayList<Actividad> act = (ArrayList<Actividad>) consulta.list();
        return act;
    }

    /**
     * Devuelve el id del monitor responsable de una actividad
     * @param sesion
     * @param act
     * @return 
     */
    public static String idMonitorResponsable(Session sesion, String act) {
        Query consulta = sesion.createNativeQuery("SELECT monitorResponsable FROM ACTIVIDAD where idActividad=:act");
        consulta.setParameter("act", act);
        String resp = consulta.getSingleResult().toString();
        return resp;
    }

    /**
     * devuelve el nombre y el precio de las actividades que realiza un socio
     * @param sesion
     * @param soc
     * @return 
     */
    public static ArrayList<Object[]> listaActividadesSocioNombreYPrecio(Session sesion, String soc) {

        Query consulta = sesion.createNativeQuery("SELECT Nombre, precioBaseMes FROM ACTIVIDAD a WHERE a.idActividad IN (SELECT r.idActividad FROM REALIZA r WHERE r.numeroSocio=:soci ) ");
        consulta.setParameter("soci", soc);

        return (ArrayList<Object[]>) consulta.list();
    }

    /**
     * Consulta que devuelve los nombres de las actividades en las que esta un
     * socio apuntado
     *
     * @param sesion
     * @param soc numeroSocio
     * @return lista con los nombres de las Actividades
     */
    public static ArrayList<String> listaActividadesSocioNombre(Session sesion, String soc) {

        Query consulta = sesion.createNativeQuery("SELECT Nombre FROM ACTIVIDAD a WHERE a.idActividad IN (SELECT r.idActividad FROM REALIZA r WHERE r.numeroSocio=:soci ) ");
        consulta.setParameter("soci", soc);

        return (ArrayList<String>) consulta.list();
    }

    /**
     * Consulta que devuelve las actividades en las que esta un socio apuntado
     *
     * @param sesion
     * @param soc numeroSocio
     * @return lista con las Actividades
     */
    public static ArrayList<Actividad> listaActividadesSocio(Session sesion, String soc) {

        Query consulta = sesion.createNativeQuery("SELECT * FROM ACTIVIDAD a WHERE a.idActividad IN (SELECT r.idActividad FROM REALIZA r WHERE r.numeroSocio=:soci ) ", Actividad.class);
        consulta.setParameter("soci", soc);

        return (ArrayList<Actividad>) consulta.list();
    }

    /**
     * devuelve la lista de actividades en las que un socio no esta inscrito
     * @param sesion
     * @param soc
     * @return 
     */
    public static ArrayList<Actividad> listaActividadesNoInscriptasSocio(Session sesion, String soc) {

        Query consulta = sesion.createNativeQuery("SELECT * FROM ACTIVIDAD a WHERE a.idActividad NOT IN (SELECT a.idActividad FROM ACTIVIDAD a WHERE a.idActividad IN (SELECT r.idActividad FROM REALIZA r WHERE r.numeroSocio=:soci )) ", Actividad.class);
        consulta.setParameter("soci", soc);

        return (ArrayList<Actividad>) consulta.list();
    }

    /**
     * devuelve la actividad correspondiente a la id (primarryKey) pasada por parametro
     * @param sesion
     * @param idAct
     * @return 
     */
    public static Actividad getActividad(Session sesion,String idAct) {
        Query consulta = sesion.createNativeQuery("SELECT * FROM ACTIVIDAD a WHERE a.idActividad=:act",Actividad.class);
        consulta.setParameter("act", idAct);
        return (Actividad) consulta.getSingleResult();
    }

    /**
     * añade a una actividad un socio, inserta en la tabla realizxa
     * @param sesion
     * @param act
     * @param s 
     */
    public static void altaActividadSocio(Session sesion, String act, Socio s) {
        Actividad a = getActividad(sesion,act);
        a.altaSocio(s);

    }

    /**
     * da de baja a un socio en una actividad, elimina de la tabla realiza 
     * 
     * @param sesion
     * @param act
     * @param s 
     */
    public static void bajaActividadSocio(Session sesion, String act, Socio s) {
        Actividad a = getActividad(sesion,act);
        a.bajaSocio(s);
    }

}
