/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Actividad;
import Vista.VistaActividad;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author kjba2
 */
public class UtilTablasActividades {
       private DefaultTableModel modeloTablaActividades;
    
     /**
     * Metodo que inicializa la tabla de VistaActividades
     * @param vMonitor VistaMonitoresObject
     */
    public UtilTablasActividades(VistaActividad vActividad){
        modeloTablaActividades = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int colum){
                return false;
            }
        };
        vActividad.jTableActividades.setModel(modeloTablaActividades); 
    }
    
    public void dibujarTablaActividades(VistaActividad vActividad){
        //Añadimos los atributos de la tabla
        String[] columnasTabla ={"idActividad","Nombre", "Descripcion","Precio Base Mes", "Monitor Responsable"};
        modeloTablaActividades.setColumnIdentifiers(columnasTabla);
        
        //No permitimos el redimensionamiento de las columnas con el raton
        vActividad.jTableActividades.getTableHeader().setResizingAllowed(false);
        vActividad.jTableActividades.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        //Fijamos el ancho de las columnas
        vActividad.jTableActividades.getColumnModel().getColumn(0).setPreferredWidth(30);
        vActividad.jTableActividades.getColumnModel().getColumn(1).setPreferredWidth(70);
        vActividad.jTableActividades.getColumnModel().getColumn(2).setPreferredWidth(300);
        vActividad.jTableActividades.getColumnModel().getColumn(3).setPreferredWidth(60);
        vActividad.jTableActividades.getColumnModel().getColumn(4).setPreferredWidth(210);
        
    }
    
    
    
    public void rellenarTablaActividades(ArrayList<Actividad> actividades){
        Object[] fila=new Object[5];
        for(Actividad actividad: actividades){
            fila[0] = actividad.getIdActividad();
            fila[1] = actividad.getNombre();
            fila[2] = actividad.getDescripcion();
            fila[3] = actividad.getPrecioBaseMes();
            fila[4] = actividad.getMonitorResponsable().getNombre();
          
            modeloTablaActividades.addRow(fila);                                                  
        }
    }
    /**
     * Vacia la tabla de Actividades
     */
    public void vaciarTablaActividades(){
        while(modeloTablaActividades.getRowCount()>0){
            modeloTablaActividades.removeRow(0);
        }
    }
}
