/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import Conexion.Conexion;
import Entidad.DiagnosticoConsulta;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import javax.swing.JTable;

/**
 *
 * @author hp
 */
public class ListarDiagnosticosConsultas extends Conexion{
    
    
    CallableStatement cst;
    ResultSet rs;
    
    
    public void Insertar(JTable tabla,int idcon){
        
        
        try {
            
            
            String sql="{call sp_DiagnosticoConsulta(?,?)}";
            this.abrirConexion();
            cst=con.prepareCall(sql);
            cst.setInt(1,idcon );
            for (int i = 0; i <tabla.getRowCount(); i++) {
                
                int id=(int)tabla.getValueAt(i, 0);
                
                cst.setInt(2, id);
                cst.executeUpdate();
                
            }
            
            
            
        } catch (Exception e) {
            System.out.println("error en insertar consulta completa:"+e.getMessage());
        }
        
        
        
    }
    
    
}
