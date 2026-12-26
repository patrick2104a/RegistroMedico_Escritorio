package Metodos;

import Conexion.Conexion;
import Entidad.Historia;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class ListarHistoria extends Conexion {

    public ArrayList<Historia> listarHistorias() {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarHistoria()}")) {
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron listar las historias", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Devuelve null si hubo un error, para distinguirlo de una busqueda sin resultados
    public ArrayList<Historia> buscarHistorias(String criterio, String busqueda) {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_BuscarHistoria(?,?)}")) {
                cst.setString(1, criterio);
                cst.setString(2, busqueda);
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron buscar las historias", e);
            return null;
        } finally {
            this.cerrarConexion();
        }
    }

    public void Agregar(Historia historia) {

        try {
            this.abrirConexion();

            if (tieneHistoria(historia.getIdpaciente())) {
                JOptionPane.showMessageDialog(null, "El paciente ya tiene historia clínica");
                return;
            }

            try (CallableStatement cst = con.prepareCall("{call sp_insertarHistoria(?,?)}")) {
                cst.setInt(1, historia.getIdpaciente());
                cst.setDate(2, historia.getFecha());
                cst.executeUpdate();
            }
            JOptionPane.showMessageDialog(null, "Historia creada correctamente");

        } catch (SQLException e) {
            Mensajes.error("No se pudo crear la historia", e);
        } finally {
            this.cerrarConexion();
        }
    }

    private boolean tieneHistoria(int idPaciente) throws SQLException {

        try (CallableStatement cst = con.prepareCall("{call sp_validarUsuario(?)}")) {
            cst.setInt(1, idPaciente);
            try (ResultSet rs = cst.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private ArrayList<Historia> leer(CallableStatement cst) throws SQLException {

        ArrayList<Historia> lista = new ArrayList<>();
        try (ResultSet rs = cst.executeQuery()) {
            while (rs.next()) {
                Historia historia = new Historia();
                historia.setId(rs.getInt("id_historia"));
                historia.setDocumento(rs.getString("Documento"));
                historia.setPaciente(rs.getString("Paciente"));
                historia.setFecha(rs.getDate("FechaHistoria"));
                lista.add(historia);
            }
        }
        return lista;
    }
}
