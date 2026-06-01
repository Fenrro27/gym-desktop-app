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
public class SocioDAO {

    /**
     * devuelve el socio del codigo pasado como parametro
     *
     * @param sesion
     * @param codSocio
     * @return
     */
    public static Socio getSocio(Session sesion, String codSocio) {
        Query consulta = sesion.createNativeQuery("SELECT * FROM SOCIO WHERE numeroSocio=:codS", Socio.class);
        consulta.setParameter("codS", codSocio);
        Socio s = (Socio) consulta.getSingleResult();
        return s;
    }

    /**
     * Devuelve la lista de socios de la bd
     *
     * @param sesion
     * @return
     */
    public static ArrayList<Socio> listaSociosHQL(Session sesion) {

        Query consulta = sesion.createQuery("SELECT m FROM Socio m", Socio.class);
        ArrayList<Socio> socios = (ArrayList<Socio>) consulta.list();
        return socios;
    }

    /**
     * Devuelve la lista de socios de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Socio> listaSociosSQL(Session sesion) {

        Query consulta = sesion.createNativeQuery("SELECT * FROM SOCIO", Socio.class);
        ArrayList<Socio> socios = (ArrayList<Socio>) consulta.list();
        return socios;
    }

    /**
     * Devuelve la lista de socios de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Socio> listaSociosNombrada(Session sesion) {

        Query consulta = sesion.createNamedQuery("Socio.findAll", Socio.class);
        ArrayList<Socio> socios = (ArrayList<Socio>) consulta.list();
        return socios;
    }
/**
 * Devuelve la lista de los dni de los socios de la bd
 * @param sesion
 * @return 
 */
    public static ArrayList<String> getDNISocios(Session sesion) {
        Query consulta = sesion.createNativeQuery("SELECT s.dni FROM SOCIO s");
        ArrayList<String> socios = (ArrayList<String>) consulta.list();
        return socios;
    }

    /**
     * Devuelve la lista de los nombres y los telefonos de los socios de la bd
     * @param sesion
     * @return 
     */
    public static ArrayList<Object[]> listaSociosNombreYTelefono(Session sesion) {

        Query consulta = sesion.createNativeQuery("SELECT Nombre, Telefono FROM SOCIO");
        ArrayList<Object[]> socios = (ArrayList<Object[]>) consulta.list();

        return socios;
    }

    /**
     * Devuelve la lista de los nombres y las categorias de los socios de la bd
     * @param sesion
     * @param cat
     * @return 
     */
    public static ArrayList<Object[]> listaSociosNombreYCategoria(Session sesion, String cat) {
        Query consulta = sesion.createNativeQuery("SELECT Nombre, Categoria FROM SOCIO s where s.categoria=:cat");
        consulta.setParameter("cat", cat);
        ArrayList<Object[]> socios = (ArrayList<Object[]>) consulta.list();

        return socios;
    }
    /**
     * Devuelve los socios de una actividad
     * @param sesion
     * @param act
     * @return 
     */
    public static ArrayList<Socio> listaSociosActividad(Session sesion, String act) {

        Query consulta = sesion.createNativeQuery("SELECT * FROM SOCIO s INNER JOIN REALIZA r ON r.numeroSocio=s.numeroSocio where idActividad=:codAct", Socio.class);
        consulta.setParameter("codAct", act);
        ArrayList<Socio> socios = (ArrayList<Socio>) consulta.list();
        return socios;
    }

    /**
     * inserta o actualiza un socio en la bd
     * @param sesion
     * @param s
     * @throws Exception 
     */
    public static void altaSocio(Session sesion, Socio s) throws Exception {
        try {
            sesion.saveOrUpdate(s);
        } catch (Exception ex) {
            System.out.println("Error interno de altaSocio: " + ex.getMessage());
        }
    }
 /**
  * Elimina un socio de la bd
  * @param sesion
  * @param nSocio
  * @throws Exception 
  */
    public static void bajaSocio(Session sesion, String nSocio) throws Exception {

        Socio s = (Socio) sesion.get(Socio.class, nSocio);
        sesion.delete(s);
    }

  /**
   * Actualiza la categoria de un determinado socio en la bd
   * @param sesion
   * @param nSocio
   * @param cat 
   */
    public static void actualizarCatSocio(Session sesion, String nSocio, String cat) {
        Socio s = (Socio) sesion.get(Socio.class, nSocio);
        s.setCategoria(cat.toCharArray()[0]);

        sesion.saveOrUpdate(s);

    }

    /**
     * inscribe un socio en una actividad
     * @param sesion
     * @param nSocio
     * @param act 
     */
    public static void inscripcionActividadSocio(Session sesion, String nSocio, String act) {
        Socio s = sesion.get(Socio.class, nSocio);
        if (s == null) {
            System.out.println("No existe el socio en la base de datos");
        } else {
            Actividad a = sesion.get(Actividad.class, act);
            if (a == null) {
                System.out.println("No existe la actividad en la base de datos");
            } else {
                a.altaSocio(s);
                sesion.saveOrUpdate(a);
            }

        }

    }
 /**
  * Da de baja a un socio de una actividad
  * @param sesion
  * @param nSocio
  * @param act 
  */
    public static void bajaActividadSocio(Session sesion, String nSocio, String act) {
        Socio s = sesion.get(Socio.class, nSocio);
        if (s == null) {
            System.out.println("No existe el socio en la base de datos");
        } else {
            Actividad a = sesion.get(Actividad.class, act);
            if (a == null) {
                System.out.println("No existe la actividad en la base de datos");
            } else {
                a.bajaSocio(s);
                sesion.saveOrUpdate(a);
            }

        }

    }
/**
 * devuelve el nombre y el telefono de los socios inscritos en una actividad
 * @param sesion
 * @param act
 * @return 
 */
    public static ArrayList<Object[]> listaSociosInscritosActividad(Session sesion, String act) {

        Query consulta = sesion.createNativeQuery("SELECT Nombre, Telefono FROM SOCIO s WHERE s.numeroSocio IN (SELECT r.numeroSocio FROM REALIZA r WHERE r.idActividad=:acti ) ");
        consulta.setParameter("acti", act);

        return (ArrayList<Object[]>) consulta.list();
    }

    /**
     * devuelve el numeroSocio mas alto de la bd
     * @param sesion
     * @return 
     */
    public static String codigoMasAlto(Session sesion) {
        Query consulta = sesion.createNativeQuery("SELECT MAX(numeroSocio) FROM SOCIO");
        return (String) consulta.getSingleResult();

    }

}
