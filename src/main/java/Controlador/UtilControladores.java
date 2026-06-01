/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clase creada para poner todo el codigo comun de los distintos controladores
 *
 * @author kjba2
 */
public class UtilControladores {

    private static String[] unoNueve = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};

    public static Boolean validaNombre(String nom) {
        return (!(nom.length() > 300) && (nom.length() != 0));
    }

    public static Boolean validaNick(String nick) {
        return !(nick.length() > 6);
    }

    /**
     * Valida la forma de una dirección de correo usando RFC 2822
     *
     * @param email cadena de texto con el email a validar
     * @return
     */
    public static Boolean validaEmail(String email) {

        if (email.length() > 50) {
            return false;
        }

        String EMAIL_REGEX = "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])";

        Pattern pattern = Pattern.compile(EMAIL_REGEX);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static boolean validarTelefono(String telefono) {
        String numero = "";
        int nLong = 0;

        if (telefono.length() != 9) {
            return false;
        }

        for (int i = 0; i < telefono.length(); i++) {
            numero = telefono.substring(i, i + 1);
            for (int j = 0; j < unoNueve.length; j++) {
                if (numero.equals(unoNueve[j])) {
                    nLong++;
                }
            }

        }
        return nLong == 9;
    }

    /**
     * Metodo que verifica que un DNI es correcto para poderlo insertar
     *
     * @param dni
     * @return
     */
    public static boolean validarDNI(String dni) {
        
        if (dni.length() != 9 || Character.isLetter(dni.charAt(8)) == false) {
            return false;
        }

        //guardamos el valor de la letra de foram que tengamos la mayuscula
        if (soloNumeros(dni) == true && letraDNI(dni).equals(dni.substring(8))) {
            return true;
        } else {
            return false;
        }
    }

    
    private static boolean soloNumeros(String dni) {

        int i, j = 0;
        String numero = "";
        int miDNILong = 0;

        for (i = 0; i < dni.length() - 1; i++) {
            numero = dni.substring(i, i + 1);
            for (j = 0; j < unoNueve.length; j++) {
                if (numero.equals(unoNueve[j])) {
                    miDNILong++;
                }
            }
        }
        if (miDNILong != 8) {
            return false;
        } else {
            return true;
        }
    }

    private static String letraDNI(String dni) {

        int miDNI = Integer.parseInt(dni.substring(0, 8));
        int resto = 0;
        String miLetra = "";
        String[] asignacionLetra = {"T", "R", "W", "A", "G", "M", "Y", "F", "P", "D", "X", "B", "N", "J", "Z", "S", "Q", "V", "H", "L", "C", "K", "E"};

        resto = miDNI % 23;

        miLetra = asignacionLetra[resto];

        return miLetra;
    }
    
    /**
     * Metodo que nos dice si la fecha de nacimiento es de un mayor de edad
     * @param fNac fecha de nacimiento de la persona
     * @return devuelve true si es mayor de edad
     */
    public static boolean esMayordeEdad(Date fNac){
       
        Calendar fechaActual = Calendar.getInstance(); //obetnemos la fecha actual
        fechaActual.add(Calendar.YEAR, -18);//restamos 18 años
        return fNac.before(fechaActual.getTime());//vemos si es mayor de edad
        
    }
}
