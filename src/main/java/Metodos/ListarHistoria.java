/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import Conexion.Conexion;
import Entidad.Historia;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 *
 * @author hp
 */
public class ListarHistoria extends Conexion {

    CallableStatement cst;
    ResultSet rs;

    public ArrayList<Historia> listarHistorias() {

        ArrayList<Historia> lista = new ArrayList<>();

        try {

            String sql = "{call sp_listarHistoria()}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            rs = cst.executeQuery();

            while (rs.next()) {

                Historia historia = new Historia();
                historia.setId(rs.getInt("id_historia"));
                historia.setDocumento(rs.getString("Documento"));
                historia.setPaciente(rs.getString("Paciente"));
                historia.setFecha(rs.getDate("FechaHistoria"));
                lista.add(historia);

            }

        } catch (Exception e) {
            System.out.println("error en listar historia 1:" + e.getMessage());
        }

        return lista;
    }

    public void Agregar(Historia historia) {

        try {

            String consulta = "{call sp_validarUsuario(?)}";
            this.abrirConexion();
            cst = con.prepareCall(consulta);
            cst.setInt(1, historia.getIdpaciente());
            rs = cst.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                
                JOptionPane.showMessageDialog(null, "El paciente ya tiene historia clinica");

            } else {

                String sql = "{call sp_insertarHistoria(?,?)}";
                this.abrirConexion();
                cst = con.prepareCall(sql);
                cst.setInt(1, historia.getIdpaciente());
                cst.setDate(2, historia.getFecha());
                cst.executeUpdate();

                JOptionPane.showMessageDialog(null, "Historia creada correctamente");

            }

        } catch (Exception e) {
            System.out.println("error en agregar historia 1:" + e.getMessage());
        }

    }
    
    public ResultSet mostrarCategoriasPorParametro(String criterio, String busqueda) {

        ResultSet rs = null;
        try {
            this.abrirConexion();
            CallableStatement cst = con.prepareCall("{call sp_BuscarHistoria(?,?)}");
            cst.setString(1, criterio);
            cst.setString(2, busqueda);
            rs = cst.executeQuery();

        } catch (Exception e) {
            System.out.println("error en mostrar por categorias:" + e.getMessage());

        }
        return rs;
    }
    
    
    
    

}
