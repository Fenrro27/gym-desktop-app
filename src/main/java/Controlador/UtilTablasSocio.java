/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Socio;
import Vista.VistaSocio;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author kjba2
 */
public class UtilTablasSocio implements KeyListener, ActionListener {
    
    private DefaultTableModel modeloTablaSocios;
    private VistaSocio vSocio;
    private TableRowSorter<DefaultTableModel> tr;
    
    public UtilTablasSocio(VistaSocio vSocio) {
        this.vSocio = vSocio;
        
        modeloTablaSocios = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int colum) {
                return false;
            }
        };
        vSocio.jTableSocios.setModel(modeloTablaSocios);
        addListeners();
    }
    
    public void dibujarTablaSocio(VistaSocio vSocio) {
        this.vSocio = vSocio;
        //Añadimos los atributos de la tabla
        String[] columnasTabla = {"Socio", "Nombre", "DNI", "Fecha de Nacimiento", "Telefono", "Correo", "Fecha de Alta", "Cat"};
        modeloTablaSocios.setColumnIdentifiers(columnasTabla);

        //No permitimos el redimensionamiento de las columnas con el raton
        vSocio.jTableSocios.getTableHeader().setResizingAllowed(false);
        vSocio.jTableSocios.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        //Fijamos el ancho de las columnas
        vSocio.jTableSocios.getColumnModel().getColumn(0).setPreferredWidth(40);
        vSocio.jTableSocios.getColumnModel().getColumn(1).setPreferredWidth(150);
        vSocio.jTableSocios.getColumnModel().getColumn(2).setPreferredWidth(70);
        vSocio.jTableSocios.getColumnModel().getColumn(3).setPreferredWidth(90);
        vSocio.jTableSocios.getColumnModel().getColumn(4).setPreferredWidth(70);
        vSocio.jTableSocios.getColumnModel().getColumn(5).setPreferredWidth(170);
        vSocio.jTableSocios.getColumnModel().getColumn(6).setPreferredWidth(60);
        vSocio.jTableSocios.getColumnModel().getColumn(7).setPreferredWidth(20);

        //Filtro
        tr = new TableRowSorter<>(modeloTablaSocios);
        vSocio.jTableSocios.setRowSorter(tr);
    }

    /**
     * Añade a la tabla de socios todos los socios
     *
     * @param socios lista de socios que se mostraran
     */
    public void rellenarTablaSocio(ArrayList<Socio> socios) {
        Object[] fila = new Object[8];
        for (Socio socio : socios) {
            fila[0] = socio.getNumeroSocio();
            fila[1] = socio.getNombre();
            fila[2] = socio.getDni();
            fila[3] = socio.getFechaNacimiento();
            fila[4] = socio.getTelefono();
            fila[5] = socio.getCorreo();
            fila[6] = socio.getFechaEntrada();
            fila[7] = socio.getCategoria();
            modeloTablaSocios.addRow(fila);
        }
    }

    /**
     * Vacia la tabla de Socios
     */
    public void vaciarTablaSocios() {
        while (modeloTablaSocios.getRowCount() > 0) {
            modeloTablaSocios.removeRow(0);
        }
    }

    //Filtro
    @Override
    public void keyTyped(KeyEvent e) {
        
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int indice = vSocio.jComboBoxFiltroSocios.getSelectedIndex() - 1;
        if (indice == -1) {
            tr.setRowFilter(RowFilter.regexFilter(vSocio.jTextFieldBusquedaSocio.getText()));
        } else {
            tr.setRowFilter(RowFilter.regexFilter(vSocio.jTextFieldBusquedaSocio.getText(), indice));
        }
        
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        vSocio.jTextFieldBusquedaSocio.setText("");
        tr.setRowFilter(RowFilter.regexFilter(vSocio.jTextFieldBusquedaSocio.getText()));
    }
    
    private void addListeners() {
        vSocio.jTextFieldBusquedaSocio.addKeyListener(this);
        vSocio.jComboBoxFiltroSocios.addActionListener(this);
    }
}
