/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import Conexion.Conexion;
import Entidad.Consulta;
import Entidad.Datos;
import Entidad.DiagnosticoConsulta;
import Entidad.Imagen;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;

/**
 *
 * @author hp
 */
public class ListarConsultas extends Conexion {

    private static final String CARPETA_IMAGENES = "C:/imagenes";

    CallableStatement cst;
    ResultSet rs;
    int idConsulta;
    Date FechaConsulta;

    public ArrayList<Consulta> listarConsultas(int id) {

        ArrayList<Consulta> lista = new ArrayList<>();

        try {

            String sql = "{call sp_listarConsultas(?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

            while (rs.next()) {

                Consulta consulta = new Consulta();
                consulta.setId(rs.getInt("id_consulta"));
                consulta.setMotivo(rs.getString("MotivoConsulta"));
                consulta.setFecha(rs.getDate("FechaConsulta"));
                FechaConsulta = consulta.getFecha();
                lista.add(consulta);

            }

        } catch (Exception e) {
            System.out.println("error al listar consultas 1:" + e.getMessage());
        }
        return lista;

    }

    public ArrayList<Consulta> listarTodasConsultas() {

        ArrayList<Consulta> lista = new ArrayList<>();

        try {

            String sql = "{call sp_listarConsultaTodo()}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            rs = cst.executeQuery();

            while (rs.next()) {

                Consulta consulta = new Consulta();
                consulta.setId(rs.getInt("id_consulta"));
                consulta.setMotivo(rs.getString("MotivoConsulta"));
                consulta.setFecha(rs.getDate("FechaConsulta"));
                lista.add(consulta);

            }

        } catch (Exception e) {
            System.out.println("error al listar consultas todos:" + e.getMessage());
        }
        return lista;

    }
    
    public ArrayList<Imagen> ListarImagenes(int id){
        
        ArrayList<Imagen>lista=new ArrayList<>();
        
        try {
            
            String sql="{call sp_ListarImagenes(?)}";
            this.abrirConexion();
            cst=con.prepareCall(sql);
            cst.setInt(1, id);
            rs=cst.executeQuery();
            
            while(rs.next()){
                
                Imagen imagen=new Imagen();
                imagen.setId(rs.getInt("id_imagen"));
                imagen.setRuta(rs.getString("ruta"));
                lista.add(imagen);
            }
            
            
            
        } catch (Exception e) {
            System.out.println("error en listar imganeese en consultas:"+e.getMessage());
        }
        
        return lista;
    }
    
    

    public ResultSet mostrarCategoriasPorParametro(String busqueda) {

        ResultSet rs = null;
        try {
            this.abrirConexion();
            CallableStatement cst = con.prepareCall("{call sp_BuscarConsulta(?)}");
            cst.setString(1, busqueda);
            rs = cst.executeQuery();

        } catch (Exception e) {
            System.out.println("error en mostrar por categorias:" + e.getMessage());

        }
        return rs;
    }

    // Guarda consulta, diagnosticos e imagenes juntos: o se guarda todo o no se guarda nada.
    // Las imagenes son opcionales, la lista puede venir vacia.
    public boolean Agregar(Consulta consulta, JTable tabla, List<String> imagenes) {

        List<Path> copiadas = new ArrayList<>();
        boolean guardado = false;

        try {

            this.abrirConexion();
            if (con == null) {
                throw new SQLException("no hay conexion con la base de datos");
            }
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
            JOptionPane.showMessageDialog(null, "No se guardo la consulta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            System.out.println("error al deshacer consulta:" + e.getMessage());
        }

        for (Path copia : copiadas) {
            try {
                Files.deleteIfExists(copia);
            } catch (IOException e) {
                System.out.println("error al borrar copia de imagen:" + e.getMessage());
            }
        }
    }

    public ArrayList<Datos> ListarConsultadiagnostico(int id) {

        ArrayList<Datos> lista = new ArrayList<>();

        try {

            String sql = "{call listar_pacientes(?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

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
                
                Date fechaNacimientoSQL = rs.getDate("fechaNacimiento");
                Date fechaconsulta=rs.getDate("FechaConsulta");

                if (fechaNacimientoSQL != null) {
                    LocalDate fechaNacimiento = fechaNacimientoSQL.toLocalDate();
                    //LocalDate fechaActual = LocalDate.now();
                    LocalDate fecha=fechaconsulta.toLocalDate();
                    int edadCalculada = Period.between(fechaNacimiento, fecha).getYears();
                    dato.setEdad(edadCalculada);  // Guardar la edad calculada
                } else {
                    dato.setEdad(0);  // Si la fecha de nacimiento es NULL, asignamos 0
                }
                
                
                lista.add(dato);

            }

        } catch (Exception e) {

            System.out.println("error en ListarConsultadiagnostico 11111:" + e.getMessage());
        }

        return lista;
    }

    public ArrayList<DiagnosticoConsulta> listaDiagConsulta(int id) {

        ArrayList<DiagnosticoConsulta> lista = new ArrayList<>();

        try {
            String sql = "{call sp_listarDiagConsulta(?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

            while (rs.next()) {

                DiagnosticoConsulta consulta = new DiagnosticoConsulta();
                consulta.setId(rs.getInt("id_diagnostico_consulta"));
                consulta.setIdconsulta(rs.getInt("id_consulta"));
                consulta.setIddiagnostico(rs.getString("CIE10"));
                consulta.setDescripcion(rs.getString("DESCRIPCION_CIE"));
                lista.add(consulta);

            }

        } catch (Exception e) {
            System.out.println("error al mostrar diagnosticos 1:" + e.getMessage());
        }
        return lista;

    }
    
    public void cargarImagen(int id, JLabel label) {

        ArrayList<String> ima = new ArrayList<>();

        try {

            String sql = "{call sp_Imagenes(?)}";
            this.abrirConexion();;
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

            while (rs.next()) {

                ima.add(rs.getString("ruta"));
            }

            for (int i = 0; i < ima.size(); i++) {

                String imagen = ima.get(i);

                File file = new File(imagen);

                if (file.exists()) {

                    ImageIcon icon = new ImageIcon(imagen);
                    Image ImagenEscala = icon.getImage().getScaledInstance(label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH);

                    switch (i) {

                        case 0:

                            label.setIcon(new ImageIcon(ImagenEscala));
                            break;
                    }

                }

            }

        } catch (Exception e) {
            System.out.println("error al caragar imagen :" + e.getMessage());
        }

    }

    

    public void cargarImagenes(int id, JLabel label, JLabel label2, JLabel label3, JLabel label4, JLabel label5, JLabel label6) {

        ArrayList<String> ima = new ArrayList<>();

        try {

            String sql = "{call sp_listarImagen(?)}";
            this.abrirConexion();;
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

            while (rs.next()) {

                ima.add(rs.getString("ruta"));
            }

            for (int i = 0; i < ima.size(); i++) {

                String imagen = ima.get(i);

                File file = new File(imagen);

                if (file.exists()) {

                    ImageIcon icon = new ImageIcon(imagen);
                    Image ImagenEscala = icon.getImage().getScaledInstance(label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH);

                    switch (i) {

                        case 0:

                            label.setIcon(new ImageIcon(ImagenEscala));
                            break;

                        case 1:

                            label2.setIcon(new ImageIcon(ImagenEscala));
                            break;

                        case 2:

                            label3.setIcon(new ImageIcon(ImagenEscala));
                            break;
                        case 3:

                            label4.setIcon(new ImageIcon(ImagenEscala));
                            break;
                        case 4:

                            label5.setIcon(new ImageIcon(ImagenEscala));
                            break;
                        case 5:

                            label6.setIcon(new ImageIcon(ImagenEscala));
                            break;

                    }

                }

            }

        } catch (Exception e) {
            System.out.println("error al caragar imagenes :" + e.getMessage());
        }

    }

    public ArrayList<Consulta> BuscarConsultas(int id, String dia, String mes, String anio) {
        ArrayList<Consulta> lista = new ArrayList<>();

        try {
            String sql = "{call sp_BuscarConsulta(?, ?, ?,?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);

            cst.setInt(1, id);

            // Enviar valores al SP, si son null, enviamos NULL al procedimiento almacenado
            if (dia != null) {
                cst.setString(2, dia);
            } else {
                cst.setNull(2, java.sql.Types.VARCHAR);
            }

            if (mes != null) {
                cst.setString(3, mes);
            } else {
                cst.setNull(3, java.sql.Types.VARCHAR);
            }

            if (anio != null) {
                cst.setString(4, anio);
            } else {
                cst.setNull(4, java.sql.Types.VARCHAR);
            }

            System.out.println("Ejecutando SP con Día: " + dia + ", Mes: " + mes + ", Año: " + anio);  // DEPURACIÓN

            rs = cst.executeQuery();

            while (rs.next()) {
                Consulta consulta = new Consulta();
                consulta.setId(rs.getInt("id_consulta"));
                consulta.setMotivo(rs.getString("MotivoConsulta"));
                consulta.setFecha(rs.getDate("FechaConsulta"));
                lista.add(consulta);
            }

        } catch (Exception e) {
            System.out.println("Error al listar consultas metodos: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Consulta> BuscarConsultast(String dia, String mes, String anio) {
        ArrayList<Consulta> lista = new ArrayList<>();

        try {
            String sql = "{call sp_BuscarConsultas(?, ?,?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);

            // Enviar valores al SP, si son null, enviamos NULL al procedimiento almacenado
            if (dia != null) {
                cst.setString(1, dia);
            } else {
                cst.setNull(1, java.sql.Types.VARCHAR);
            }

            if (mes != null) {
                cst.setString(2, mes);
            } else {
                cst.setNull(2, java.sql.Types.VARCHAR);
            }

            if (anio != null) {
                cst.setString(3, anio);
            } else {
                cst.setNull(3, java.sql.Types.VARCHAR);
            }

            System.out.println("Ejecutando SP con Día: " + dia + ", Mes: " + mes + ", Año: " + anio);  // DEPURACIÓN

            rs = cst.executeQuery();

            while (rs.next()) {
                Consulta consulta = new Consulta();
                consulta.setId(rs.getInt("id_consulta"));
                consulta.setMotivo(rs.getString("MotivoConsulta"));
                consulta.setFecha(rs.getDate("FechaConsulta"));
                lista.add(consulta);
            }

        } catch (Exception e) {
            System.out.println("Error al listar consultas metodossssssss: " + e.getMessage());
        }
        return lista;
    }

    public List<String> cargarImagenesPdf(int id) {
        List<String> imagenes = new ArrayList<>();

        try {
            String sql = "{call sp_listarImagen(?)}";
            this.abrirConexion();
            cst = con.prepareCall(sql);
            cst.setInt(1, id);
            rs = cst.executeQuery();

            while (rs.next()) {
                imagenes.add(rs.getString("ruta")); // Guarda las rutas en la lista
            }

        } catch (Exception e) {
            System.out.println("Error al cargar imágenes: " + e.getMessage());
        }
        return imagenes;
    }
    
    
    
   
    

}
