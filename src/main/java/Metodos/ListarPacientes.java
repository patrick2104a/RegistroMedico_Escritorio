package Metodos;

import Conexion.Conexion;
import Entidad.Paciente;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class ListarPacientes extends Conexion {

    public ArrayList<Paciente> listaPacientes() {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarPaciente()}")) {
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron listar los pacientes", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Devuelve null si hubo un error, para distinguirlo de una busqueda sin resultados
    public ArrayList<Paciente> buscarPacientes(String criterio, String busqueda) {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_BuscarPacientes(?,?)}")) {
                cst.setString(1, criterio);
                cst.setString(2, busqueda);
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron buscar los pacientes", e);
            return null;
        } finally {
            this.cerrarConexion();
        }
    }

    // Devuelve el paciente con ese documento exacto, o null si no esta registrado
    public Paciente BuscarPorDocumento(String documento) {

        ArrayList<Paciente> encontrados = buscarPacientes("id", documento);

        if (encontrados != null) {
            // El procedure busca por "empieza con", por eso se compara el documento completo
            for (Paciente paciente : encontrados) {
                if (documento.equals(paciente.getIdentificacion())) {
                    return paciente;
                }
            }
        }
        return null;
    }

    // Devuelve true solo si el paciente quedo guardado
    public boolean AgregarPaciente(Paciente paciente) {

        try {
            this.abrirConexion();

            if (existeDocumento(paciente.getIdentificacion())) {
                JOptionPane.showMessageDialog(null, "Ya existe un paciente con esa identificación");
                return false;
            }

            try (CallableStatement cst = con.prepareCall("{call sp_insertarPaciente(?,?,?,?,?,?)}")) {
                cst.setString(1, paciente.getIdentificacion());
                cst.setString(2, paciente.getNombre());
                cst.setString(3, paciente.getApPaterno());
                cst.setString(4, paciente.getApMaterno());
                cst.setDate(5, paciente.getFcehaNacimiento());
                cst.setString(6, paciente.getTelefono());
                cst.executeUpdate();
            }
            JOptionPane.showMessageDialog(null, "Paciente registrado correctamente");
            return true;

        } catch (SQLException e) {
            Mensajes.error("No se pudo guardar el paciente", e);
            return false;
        } finally {
            this.cerrarConexion();
        }
    }

    private boolean existeDocumento(String documento) throws SQLException {

        try (CallableStatement cst = con.prepareCall("{call sp_validardni(?)}")) {
            cst.setString(1, documento);
            try (ResultSet rs = cst.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private ArrayList<Paciente> leer(CallableStatement cst) throws SQLException {

        ArrayList<Paciente> lista = new ArrayList<>();
        try (ResultSet rs = cst.executeQuery()) {
            while (rs.next()) {
                Paciente paciente = new Paciente();
                paciente.setId(rs.getInt("id_Paciente"));
                paciente.setIdentificacion(rs.getString("Documento"));
                paciente.setNombre(rs.getString("nombre"));
                paciente.setApPaterno(rs.getString("apellido_paterno"));
                paciente.setApMaterno(rs.getString("apellido_materno"));
                paciente.setFcehaNacimiento(rs.getDate("fechaNacimiento"));
                paciente.setTelefono(rs.getString("telefono"));
                lista.add(paciente);
            }
        }
        return lista;
    }
}
