/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;

/**
 *
 * @author hp
 */
public class Conexion {
    
    private String url="jdbc:mysql://localhost:3306/registro";
    private String user="root";
    private String pass="";
    protected Connection con;
    
    public void abrirConexion(){
        
        try {
            
            con=DriverManager.getConnection(url, user, pass);
            
            System.out.println("conexion okkkkk");
            
            
            
        } catch (Exception e) {
            System.out.println("conexion sin extito:"+e.getMessage());
        }
        
    }
    
    public void cerrarConexion(){
        
        try {
            
             if(con!=null && !con.isClosed()){
            con.close();
        }
            
        } catch (Exception e) {
            System.out.println("error al cerrar conexion:"+e.getMessage());
        }
        
       
        
    }
    
}
