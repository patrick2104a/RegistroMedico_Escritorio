/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import Conexion.Conexion;
import Entidad.Paciente;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 *
 * @author hp
 */
public class ListarPacientes extends Conexion {

    CallableStatement cst;
    ResultSet rs;

    public ArrayList<Paciente> listaPacientes() {

        ArrayList<Paciente> lista = new ArrayList<>();

        try {

            String sql = "{call sp_listarPaciente()}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            rs = cst.executeQuery();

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

            return lista;

        } catch (Exception e) {
            System.out.println("error al listar pacientes:" + e.getMessage());
        }

        return null;

    }

    public void AgregarPaciente(Paciente paciente) {

        try {

            String consulta = "{call sp_validardni(?)}";
            this.abrirConexion();
            cst = con.prepareCall(consulta);
            cst.setString(1, paciente.getIdentificacion());
            rs = cst.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {

                JOptionPane.showMessageDialog(null, "Identificacion ya existente");

            } else {

                String sql = "{call sp_insertarPaciente(?,?,?,?,?,?)}";
                this.abrirConexion();
                cst = con.prepareCall(sql);
                cst.setString(1, paciente.getIdentificacion());
                cst.setString(2, paciente.getNombre());
                cst.setString(3, paciente.getApPaterno());
                cst.setString(4, paciente.getApMaterno());
                cst.setDate(5, paciente.getFcehaNacimiento());
                cst.setString(6, paciente.getTelefono());

                cst.executeUpdate();
                JOptionPane.showMessageDialog(null, "Paciente ingresado con exito");

            }

        } catch (Exception e) {
            System.out.println("error al insertar:" + e.getMessage());
        }

    }

    // Devuelve el paciente con ese documento exacto, o null si no esta registrado
    public Paciente BuscarPorDocumento(String documento) {

        try (ResultSet res = MostrarPacientesPorParametros("id", documento)) {

            // El procedure busca por "empieza con", por eso se compara el documento completo
            while (res != null && res.next()) {
                if (documento.equals(res.getString("Documento"))) {
                    Paciente paciente = new Paciente();
                    paciente.setId(res.getInt("id_Paciente"));
                    paciente.setIdentificacion(documento);
                    paciente.setNombre(res.getString("nombre"));
                    paciente.setApPaterno(res.getString("apellido_paterno"));
                    paciente.setApMaterno(res.getString("apellido_materno"));
                    return paciente;
                }
            }

        } catch (Exception e) {
            System.out.println("error al buscar paciente por documento:" + e.getMessage());
        } finally {
            this.cerrarConexion();
        }
        return null;
    }

    public ResultSet MostrarPacientesPorParametros(String criterio, String busqueda) {

        ResultSet rs = null;

        try {

            this.abrirConexion();
            CallableStatement cst = con.prepareCall("{call sp_BuscarPacientes(?,?)}");
            cst.setString(1, criterio);
            cst.setString(2, busqueda);
            rs = cst.executeQuery();

        } catch (Exception e) {
            System.out.println("error en mostrar pacientes:" + e.getMessage());
        }

        return rs;

    }

}
