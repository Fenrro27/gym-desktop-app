/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Monitor;
import Vista.VistaMonitor;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author kjba2
 */
public class UtilTablasMonitor {
    
    private DefaultTableModel modeloTablaMonitores;
    
     /**
     * Metodo que inicializa la tabla de VistaMonitores
     * @param vMonitor VistaMonitoresObject
     */
    public UtilTablasMonitor(VistaMonitor vMonitor){
        modeloTablaMonitores = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int colum){
                return false;
            }
        };
        vMonitor.jTableMonitores.setModel(modeloTablaMonitores); 
    }
    
    public void dibujarTablaMonitores(VistaMonitor vMonitor){
        //Añadimos los atributos de la tabla
        String[] columnasTabla ={"Codigo","Nombre", "DNI","Telefono", "Correo", "Fecha Incorporacion","Nick"};
        modeloTablaMonitores.setColumnIdentifiers(columnasTabla);
        
        //No permitimos el redimensionamiento de las columnas con el raton
        vMonitor.jTableMonitores.getTableHeader().setResizingAllowed(false);
        vMonitor.jTableMonitores.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        //Fijamos el ancho de las columnas
        vMonitor.jTableMonitores.getColumnModel().getColumn(0).setPreferredWidth(40);
        vMonitor.jTableMonitores.getColumnModel().getColumn(1).setPreferredWidth(240);
        vMonitor.jTableMonitores.getColumnModel().getColumn(2).setPreferredWidth(70);
        vMonitor.jTableMonitores.getColumnModel().getColumn(3).setPreferredWidth(70);
        vMonitor.jTableMonitores.getColumnModel().getColumn(4).setPreferredWidth(200);
        vMonitor.jTableMonitores.getColumnModel().getColumn(5).setPreferredWidth(150);
        vMonitor.jTableMonitores.getColumnModel().getColumn(6).setPreferredWidth(60);
        
        
    }
   
    /**
     * Añade a la tabla de monitores todos los monitores 
     * @param monitores lista de monitores que se mostraran
     */
    public void rellenarTablaMonitores(ArrayList<Monitor> monitores){
        Object[] fila=new Object[7];
        for(Monitor monitor: monitores){
            fila[0] = monitor.getCodMonitor();
            fila[1] = monitor.getNombre();
            fila[2] = monitor.getDni();
            fila[3] = monitor.getTelefono();
            fila[4] = monitor.getCorreo();
            fila[5] = monitor.getFechaEntrada();
            fila[6] = monitor.getNick();
            modeloTablaMonitores.addRow(fila);                                                  
        }
    }
    
    /**
     * Vacia la tabla de Monitores
     */
    public void vaciarTablaMonitores(){
        while(modeloTablaMonitores.getRowCount()>0){
            modeloTablaMonitores.removeRow(0);
        }
    }
}
