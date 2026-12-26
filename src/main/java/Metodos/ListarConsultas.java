package Metodos;

import Conexion.Conexion;
import Entidad.Consulta;
import Entidad.Datos;
import Entidad.DiagnosticoConsulta;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;

public class ListarConsultas extends Conexion {

    private static final String CARPETA_IMAGENES = "C:/imagenes";

    public ArrayList<Consulta> listarConsultas(int idHistoria) {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarConsultas(?)}")) {
                cst.setInt(1, idHistoria);
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron listar las consultas", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Un filtro en null significa "todos"
    public ArrayList<Consulta> BuscarConsultas(int idHistoria, String dia, String mes, String anio) {

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_BuscarConsulta(?,?,?,?)}")) {
                cst.setInt(1, idHistoria);
                cst.setString(2, dia);
                cst.setString(3, mes);
                cst.setString(4, anio);
                return leer(cst);
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron buscar las consultas", e);
            return new ArrayList<>();
        } finally {
            this.cerrarConexion();
        }
    }

    // Guarda consulta, diagnosticos e imagenes juntos: o se guarda todo o no se guarda nada.
    // Las imagenes son opcionales, la lista puede venir vacia.
    public boolean Agregar(Consulta consulta, JTable tabla, List<String> imagenes) {

        List<Path> copiadas = new ArrayList<>();
        int idConsulta;
        boolean guardado = false;

        try {

            this.abrirConexion();
            con.setAutoCommit(false);

            try (CallableStatement ps = con.prepareCall("{call sp_insertarConsulta(?,?,?,?,?,?,?,?,?,?,?)}")) {
                ps.setInt(1, consulta.getIdhistoria());
                ps.setString(2, consulta.getCardiaca());
                ps.setString(3, consulta.getArterial());
                ps.setString(4, consulta.getRespiratorio());
                ps.setString(5, consulta.getTemperatura());
                ps.setString(6, consulta.getMotivo());
                ps.setString(7, consulta.getAnamnesis());
                ps.setString(8, consulta.getFisico());
                ps.setString(9, consulta.getAuxiliar());
                ps.setDate(10, consulta.getFecha());
                ps.registerOutParameter(11, java.sql.Types.INTEGER);
                ps.executeUpdate();
                idConsulta = ps.getInt(11);
            }

            try (CallableStatement ps = con.prepareCall("{call sp_DiagnosticoConsulta(?,?)}")) {
                for (int i = 0; i < tabla.getRowCount(); i++) {
                    ps.setInt(1, idConsulta);
                    ps.setString(2, tabla.getValueAt(i, 0).toString());
                    ps.executeUpdate();
                }
            }

            try (CallableStatement ps = con.prepareCall("{call sp_insertarImagen(?,?)}")) {
                for (String origen : imagenes) {
                    Path destino = copiarImagen(origen, copiadas);
                    ps.setString(1, destino.toString());
                    ps.setInt(2, idConsulta);
                    ps.executeUpdate();
                }
            }

            con.commit();
            guardado = true;

        } catch (SQLException | IOException e) {
            Mensajes.error("No se guardó la consulta", e);
        } finally {
            if (!guardado) {
                deshacer(copiadas);
            }
            this.cerrarConexion();
        }
        return guardado;
    }

    // Copia la imagen con un nombre unico para no reemplazar la de otro paciente
    private Path copiarImagen(String origen, List<Path> copiadas) throws IOException {

        Path carpeta = Path.of(CARPETA_IMAGENES);
        Files.createDirectories(carpeta);

        String extension = origen.substring(origen.lastIndexOf('.')).toLowerCase();
        Path destino = carpeta.resolve(UUID.randomUUID() + extension);
        copiadas.add(destino);
        Files.copy(Path.of(origen), destino);
        return destino;
    }

    private void deshacer(List<Path> copiadas) {

        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException e) {
            System.err.println("Error al deshacer consulta:" + e.getMessage());
        }

        for (Path copia : copiadas) {
            try {
                Files.deleteIfExists(copia);
            } catch (IOException e) {
                System.err.println("Error al borrar copia de imagen:" + e.getMessage());
            }
        }
    }

    public ArrayList<Datos> ListarConsultadiagnostico(int id) {

        ArrayList<Datos> lista = new ArrayList<>();

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call listar_pacientes(?)}")) {
                cst.setInt(1, id);
                try (ResultSet rs = cst.executeQuery()) {
                    while (rs.next()) {
                        Datos dato = new Datos();
                        dato.setIdconsulta(rs.getInt("id_consulta"));
                        dato.setIdentificacion(rs.getString("Documento"));
                        dato.setPaciente(rs.getString("Pacientes"));
                        dato.setFechaN(rs.getDate("fechaNacimiento"));
                        dato.setFc(rs.getString("FrecuenciaCardiaca"));
                        dato.setPa(rs.getString("PresionArterial"));
                        dato.setFr(rs.getString("FrecuenciaRespiratoria"));
                        dato.setTem(rs.getString("Temperatura"));
                        dato.setMotivo(rs.getString("MotivoConsulta"));
                        dato.setAnam(rs.getString("Anamnesis"));
                        dato.setFisico(rs.getString("ExamenFisico"));
                        dato.setAuxiliar(rs.getString("ExamenAuxiliar"));
                        dato.setFecha(rs.getDate("FechaConsulta"));
                        dato.setEdad(edadEn(rs.getDate("fechaNacimiento"), rs.getDate("FechaConsulta")));
                        lista.add(dato);
                    }
                }
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron cargar los datos de la consulta", e);
        } finally {
            this.cerrarConexion();
        }
        return lista;
    }

    // Edad que tenia el paciente el dia de la consulta, 0 si no se conoce su nacimiento
    private int edadEn(Date nacimiento, Date consulta) {

        return nacimiento == null ? 0 : Period.between(nacimiento.toLocalDate(), consulta.toLocalDate()).getYears();
    }

    public ArrayList<DiagnosticoConsulta> listaDiagConsulta(int id) {

        ArrayList<DiagnosticoConsulta> lista = new ArrayList<>();

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarDiagConsulta(?)}")) {
                cst.setInt(1, id);
                try (ResultSet rs = cst.executeQuery()) {
                    while (rs.next()) {
                        DiagnosticoConsulta consulta = new DiagnosticoConsulta();
                        consulta.setId(rs.getInt("id_diagnostico_consulta"));
                        consulta.setIdconsulta(rs.getInt("id_consulta"));
                        consulta.setIddiagnostico(rs.getString("CIE10"));
                        consulta.setDescripcion(rs.getString("DESCRIPCION_CIE"));
                        lista.add(consulta);
                    }
                }
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron cargar los diagnósticos", e);
        } finally {
            this.cerrarConexion();
        }
        return lista;
    }

    // Muestra cada imagen de la consulta en su etiqueta, en orden
    public void cargarImagenes(int id, JLabel... etiquetas) {

        try {
            List<String> rutas = cargarImagenesPdf(id);

            for (int i = 0; i < rutas.size() && i < etiquetas.length; i++) {
                if (new File(rutas.get(i)).exists()) {
                    // Todas usan el tamano de la primera, la unica visible al abrir la ventana
                    Image imagen = new ImageIcon(rutas.get(i)).getImage().getScaledInstance(
                            etiquetas[0].getWidth(), etiquetas[0].getHeight(), Image.SCALE_SMOOTH);
                    etiquetas[i].setIcon(new ImageIcon(imagen));
                }
            }
        } catch (SQLException e) {
            Mensajes.error("No se pudieron cargar las imágenes", e);
        }
    }

    // Rutas de las imagenes de la consulta. El error lo maneja quien llama, para no generar un PDF incompleto
    public List<String> cargarImagenesPdf(int id) throws SQLException {

        List<String> rutas = new ArrayList<>();

        try {
            this.abrirConexion();
            try (CallableStatement cst = con.prepareCall("{call sp_listarImagen(?)}")) {
                cst.setInt(1, id);
                try (ResultSet rs = cst.executeQuery()) {
                    while (rs.next()) {
                        rutas.add(rs.getString("ruta"));
                    }
                }
            }
        } finally {
            this.cerrarConexion();
        }
        return rutas;
    }

    private ArrayList<Consulta> leer(CallableStatement cst) throws SQLException {

        ArrayList<Consulta> lista = new ArrayList<>();
        try (ResultSet rs = cst.executeQuery()) {
            while (rs.next()) {
                Consulta consulta = new Consulta();
                consulta.setId(rs.getInt("id_consulta"));
                consulta.setMotivo(rs.getString("MotivoConsulta"));
                consulta.setFecha(rs.getDate("FechaConsulta"));
                lista.add(consulta);
            }
        }
        return lista;
    }
}
