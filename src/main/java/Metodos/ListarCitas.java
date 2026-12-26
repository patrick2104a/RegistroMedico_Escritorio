package Metodos;

import Conexion.Conexion;
import Entidad.Cita;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class ListarCitas extends Conexion {

    // Codigo de MySQL para un valor repetido en un indice unico (uk_cita_fecha_hora)
    private static final int HORARIO_OCUPADO = 1062;

    public boolean Agregar(Cita cita) {

        try {
            conectar();
            try (CallableStatement cst = con.prepareCall("{call sp_insertarCita(?,?,?,?,?)}")) {
                cst.setString(1, cita.getDni());
                cst.setString(2, cita.getNombre());
                cst.setString(3, cita.getApellido());
                cst.setDate(4, cita.getFecha());
                cst.setString(5, cita.getHora());
                cst.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == HORARIO_OCUPADO) {
                JOptionPane.showMessageDialog(null, "Ya hay una cita en esa fecha y hora, elija otro horario");
            } else {
                mostrarError("No se pudo guardar la cita", e);
            }
            return false;
        } finally {
            this.cerrarConexion();
        }
    }

    public ArrayList<Cita> listarCitas() {

        try {
            conectar();
            try (CallableStatement cst = con.prepareCall("{call sp_listarCitas()}")) {
                return leer(cst);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron listar las citas", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Un filtro en null significa "todos"
    public ArrayList<Cita> BuscarCitas(String dia, String mes, String anio) {

        try {
            conectar();
            try (CallableStatement cst = con.prepareCall("{call sp_BuscarCitas(?,?,?)}")) {
                cst.setString(1, dia);
                cst.setString(2, mes);
                cst.setString(3, anio);
                return leer(cst);
            }
        } catch (SQLException e) {
            mostrarError("No se pudieron buscar las citas", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    public boolean CambiarEstado(int id, String estado) {

        try {
            conectar();
            try (CallableStatement cst = con.prepareCall("{call sp_cambiarEstadoCita(?,?)}")) {
                cst.setInt(1, id);
                cst.setString(2, estado);
                cst.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            mostrarError("No se pudo cambiar el estado", e);
            return false;
        } finally {
            this.cerrarConexion();
        }
    }

    private ArrayList<Cita> leer(CallableStatement cst) throws SQLException {

        ArrayList<Cita> lista = new ArrayList<>();
        try (ResultSet rs = cst.executeQuery()) {
            while (rs.next()) {
                Cita cita = new Cita();
                cita.setId(rs.getInt("id_cita"));
                cita.setDni(rs.getString("dni"));
                cita.setNombre(rs.getString("nombre"));
                cita.setApellido(rs.getString("apellido"));
                cita.setFecha(rs.getDate("fecha"));
                cita.setHora(rs.getString("hora").substring(0, 5)); // 08:30:00 -> 08:30
                cita.setEstado(rs.getString("estado"));
                lista.add(cita);
            }
        }
        return lista;
    }

    private void conectar() throws SQLException {
        this.abrirConexion();
        if (con == null) {
            throw new SQLException("no hay conexion con la base de datos");
        }
    }

    private void mostrarError(String mensaje, SQLException e) {
        JOptionPane.showMessageDialog(null, mensaje + ": " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
