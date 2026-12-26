package Metodos;

import Conexion.Conexion;
import Entidad.Diagnosticos;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class listarDiagnosticos extends Conexion {

    public ArrayList<Diagnosticos> listaDiagnostico() {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarDiagnostico()}")) {
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron listar los diagnósticos", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Devuelve null si hubo un error, para distinguirlo de una busqueda sin resultados
    public ArrayList<Diagnosticos> buscarDiagnosticos(String criterio, String busqueda) {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_Buscar(?,?)}")) {
                cst.setString(1, criterio);
                cst.setString(2, busqueda);
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron buscar los diagnósticos", e);
            return null;
        } finally {
            this.cerrarConexion();
        }
    }

    // Lista con el diagnostico de ese codigo, vacia si no existe o null si hubo un error
    public ArrayList<Diagnosticos> ObtenerDiagnostico(String codigo) {

        ArrayList<Diagnosticos> lista = new ArrayList<>();

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_obtenerDiagnostico(?)}")) {
                cst.setString(1, codigo);
                try (ResultSet rs = cst.executeQuery()) {
                    if (rs.next()) {
                        Diagnosticos diagnostico = new Diagnosticos();
                        diagnostico.setDescripcion(rs.getString("DESCRIPCION_CIE"));
                        lista.add(diagnostico);
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            Mensajes.error("No se pudo buscar el diagnóstico", e);
            return null;
        } finally {
            this.cerrarConexion();
        }
    }

    private ArrayList<Diagnosticos> leer(CallableStatement cst) throws SQLException {

        ArrayList<Diagnosticos> lista = new ArrayList<>();
        try (ResultSet rs = cst.executeQuery()) {
            while (rs.next()) {
                Diagnosticos diagnostico = new Diagnosticos();
                diagnostico.setId(rs.getString("CIE10"));
                diagnostico.setDescripcion(rs.getString("DESCRIPCION_CIE"));
                lista.add(diagnostico);
            }
        }
        return lista;
    }
}
