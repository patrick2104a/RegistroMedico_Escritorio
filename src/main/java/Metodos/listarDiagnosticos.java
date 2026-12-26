/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import Conexion.Conexion;

import Entidad.Diagnosticos;


import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 *
 * @author hp
 */
public class listarDiagnosticos extends Conexion {

    CallableStatement cst;
    ResultSet rs;

    public ArrayList<Diagnosticos> listaDiagnostico() {

        ArrayList<Diagnosticos> lista = new ArrayList<>();

        try {

            String sql = "{call sp_listarDiagnostico()}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            rs = cst.executeQuery();

            while (rs.next()) {

                Diagnosticos diag = new Diagnosticos();

                diag.setId(rs.getString("CIE10"));
                diag.setDescripcion(rs.getString("DESCRIPCION_CIE"));
                lista.add(diag);
            }

            return lista;

        } catch (Exception e) {
            System.out.println("error al listar diagnosticos 1:" + e.getMessage());
        }

        return null;
    }

    public ResultSet mostrarCategoriasPorParametro(String criterio, String busqueda) {

        ResultSet rs = null;
        try {
            this.abrirConexion();
            CallableStatement cst = con.prepareCall("{call sp_Buscar(?,?)}");
            cst.setString(1, criterio);
            cst.setString(2, busqueda);
            rs = cst.executeQuery();

        } catch (Exception e) {
            System.out.println("error en mostrar por categorias:" + e.getMessage());

        }
        return rs;
    }
    
    
     public ArrayList<Diagnosticos> ObtenerDiagnostico(String buscar) {

        ArrayList<Diagnosticos> lista = new ArrayList<Diagnosticos>();

        try {

            String sql = "{call sp_obtenerDiagnostico(?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            cst.setString(1, buscar);
            rs = cst.executeQuery();

            if (rs.next()) {

                Diagnosticos diagnostico = new Diagnosticos();

                diagnostico.setDescripcion(rs.getString("DESCRIPCION_CIE"));

                lista.add(diagnostico);

            }

            return lista;

        } catch (Exception e) {
            System.out.println("error en buscarDiagnosticos 1:" + e.getMessage());

        }

        return null;

    }
    
    

}
