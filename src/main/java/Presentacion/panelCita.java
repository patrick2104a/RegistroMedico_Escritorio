/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Presentacion;

import Entidad.Consulta;
import Metodos.listarDiagnosticos;
import java.awt.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import Entidad.Diagnosticos;
import Entidad.Historia;
import Metodos.ListarConsultas;
import Metodos.Mensajes;
import Metodos.ListarHistoria;
import java.awt.Dimension;
import java.sql.Date;
import java.time.LocalDate;
import javax.swing.SwingConstants;

/**
 *
 * @author hp
 */
public class panelCita extends javax.swing.JPanel {

    /**
     * Creates new form panelCita
     */
    public DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

    };

    // Imagen elegida en cada recuadro (opcional). Se copia recien al guardar la consulta
    private Map<JLabel, String> imagenes = new LinkedHashMap<>();
    private Diagnostico diagnostico = new Diagnostico();
    public int idPaciente;
    public int idhistoria;

    public panelCita() {
        initComponents();
        Columnas();
        Etiqueta();
        escribir();

    }
    ////////////////////////////////////////////////////

    public void escribir() {

        textAnamnesis.setLineWrap(true);
        textAnamnesis.setWrapStyleWord(true);
        textFisico.setLineWrap(true);
        textFisico.setWrapStyleWord(true);
        textAuxiliar.setLineWrap(true);
        textAuxiliar.setWrapStyleWord(true);

    }

    public String Validar() {

        if (txtCardiaca.getText().equals("")) {

            return "Ingrese Frecuencia Cardiaca";
        } else if (txtArterial.getText().equals("")) {

            return "Ingrese Presion Arterial";
        } else if (txtRespiratoria.getText().equals("")) {
            return "Ingrese Frecuencia Respiratoria";
        } else if (txtTemperatura.getText().equals("")) {
            return "Ingrese Temperatura";
        } else if (txtConsulta.getText().equals("")) {
            return "Ingrese Motivo Consulta";
        } else if (textAnamnesis.getText().equals("")) {
            return "Ingrese Anamnesis";
        } else if (textFisico.getText().equals("")) {
            return "Ingrese Examen Fisico";

        } else if (textAuxiliar.getText().equals("")) {

            return "Ingrese Examen Auxiliar";
        } else if (tblDatos.getRowCount() == 0) {

            return "Ingrese Diagnosticos";
        } else {
            return "";
        }
    }

    ////////////////////////////////////////////////////7
    public void Etiqueta() {

        // Crear un JLabel con tamaño fijo
        gifLabel.setPreferredSize(new Dimension(300, 300));
        gifLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gifLabel.setVerticalAlignment(SwingConstants.CENTER);

        // Ajustar el GIF al tamaño del JLabel
        try {
            ImageIcon gifIcon = new ImageIcon("src/main/resources/imagenes/reporte-de-salud.gif"); // Ruta al GIF
            Image scaledGif = gifIcon.getImage().getScaledInstance(
                    gifLabel.getPreferredSize().width,
                    gifLabel.getPreferredSize().height,
                    Image.SCALE_DEFAULT
            );

            gifLabel.setIcon(new ImageIcon(scaledGif));
        } catch (Exception e) {
            e.printStackTrace();
            gifLabel.setText("Error cargando el GIF");
        }

    }

    /////////////////////////////////////////////////
    public void Columnas() {

        model.addColumn("Codigo");
        model.addColumn("Descripcion");
        tblDatos.setModel(model);

    }

    public void AgregarDato(String dato1) {

        txtIds.setText(dato1);
        idhistoria = Integer.parseInt(dato1);

    }

    public void AgregarDiagnostico(String dato, String dato2) {

        txtCodigo.setText(dato);
        textDescripcion.setText("");
        textDescripcion.append(dato2);
        textDescripcion.setLineWrap(true);
        textDescripcion.setWrapStyleWord(true);

    }

    String CodigoCie() {

        return txtCodigo.getText();
    }

    String DescripcionCie() {

        return textDescripcion.getText();
    }

    public void AgregarTable() {

        String filas[] = new String[2];
        filas[0] = CodigoCie();
        filas[1] = DescripcionCie();
        model.addRow(filas);
        tblDatos.setModel(model);

    }

    public void BuscarDiagnostico() {

        try {

            String descripcion = "";

            String codigo = txtCodigo.getText();

            listarDiagnosticos lista = new listarDiagnosticos();
            ArrayList<Diagnosticos> diag = lista.ObtenerDiagnostico(codigo);
            if (diag == null) {
                return; // el error ya se mostro
            }
            Iterator ite = diag.iterator();

            if (ite.hasNext()) {

                Diagnosticos diagnostico = new Diagnosticos();
                diagnostico = (Diagnosticos) ite.next();
                descripcion = diagnostico.getDescripcion();

            } else {

                JOptionPane.showMessageDialog(null, "El diagnóstico no existe");
            }
            textDescripcion.setText("");
            textDescripcion.setLineWrap(true);
            textDescripcion.setWrapStyleWord(true);
            textDescripcion.append(descripcion + "\n");

        } catch (Exception e) {
            Mensajes.error("No se pudo buscar el diagnóstico", e);
        }

    }

    public boolean BuscarDiagnost() {

        try {

            String descripcion = "";

            String codigo = txtCodigo.getText();

            listarDiagnosticos lista = new listarDiagnosticos();
            ArrayList<Diagnosticos> diag = lista.ObtenerDiagnostico(codigo);
            if (diag == null) {
                return false; // el error ya se mostro
            }
            Iterator ite = diag.iterator();

            if (ite.hasNext()) {

                Diagnosticos diagnostico = new Diagnosticos();
                diagnostico = (Diagnosticos) ite.next();
                descripcion = diagnostico.getDescripcion();
                

            } else {

                JOptionPane.showMessageDialog(null, "El diagnóstico no existe");
                return false;

            }
            textDescripcion.setText("");
            textDescripcion.setLineWrap(true);
            textDescripcion.setWrapStyleWord(true);
            textDescripcion.append(descripcion + "\n");

        } catch (Exception e) {
            Mensajes.error("No se pudo buscar el diagnóstico", e);
            return false;
        }

        return true;

    }

    //////////////////////////////////////////////////////////////////////////////////////////
    public void InsertarConsulta() {

        try {

            LocalDate fecha = LocalDate.now();

            ListarConsultas lista = new ListarConsultas();
            Consulta consulta = new Consulta();
            consulta.setIdhistoria(idhistoria);
            consulta.setCardiaca(txtCardiaca.getText());
            consulta.setArterial(txtArterial.getText());
            consulta.setRespiratorio(txtRespiratoria.getText());
            consulta.setTemperatura(txtTemperatura.getText());
            consulta.setMotivo(txtConsulta.getText());
            consulta.setAnamnesis(textAnamnesis.getText());
            consulta.setFisico(textFisico.getText());
            consulta.setAuxiliar(textAuxiliar.getText());
            consulta.setFecha(Date.valueOf(fecha));

            if (lista.Agregar(consulta, tblDatos, new ArrayList<>(imagenes.values()))) {
                JOptionPane.showMessageDialog(null, "Se agrego consulta correctamente");
                Limpiar();
            }

        } catch (Exception e) {
            Mensajes.error("No se pudo guardar la consulta", e);
        }

    }

    //////////////////////////////////////////////////////////////////////////////////////////
    public void selectImagen(JLabel label) {

        JFileChooser filechooser = new JFileChooser();
        filechooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        filechooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) {
                    return true;
                }
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif");
            }

            @Override
            public String getDescription() {
                return "Archivos de Imagen (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });

        int result = filechooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            ColocarImagen(filechooser.getSelectedFile(), label);
        }
    }

    public void ColocarImagen(File archivo, JLabel label) {

        ImageIcon imageIcon = new ImageIcon(archivo.getPath());
        Image scaledImage = imageIcon.getImage().getScaledInstance(label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH);
        label.setText("");
        label.setIcon(new ImageIcon(scaledImage));
        imagenes.put(label, archivo.getPath());
    }

    // Solo quita la imagen del formulario, el archivo original no se borra
    public void eliminarImagen(JLabel label) {

        if (imagenes.remove(label) == null) {
            JOptionPane.showMessageDialog(null, "No hay ninguna imagen cargada para eliminar.");
            return;
        }
        label.setIcon(null);
        label.setText("Sin imagen");
    }

    // Deja el formulario vacio para no guardar dos veces la misma consulta
    public void Limpiar() {

        txtCardiaca.setText("");
        txtArterial.setText("");
        txtRespiratoria.setText("");
        txtTemperatura.setText("");
        txtConsulta.setText("");
        textAnamnesis.setText("");
        textFisico.setText("");
        textAuxiliar.setText("");
        txtCodigo.setText("");
        textDescripcion.setText("");
        model.setRowCount(0);

        for (JLabel label : imagenes.keySet()) {
            label.setIcon(null);
        }
        imagenes.clear();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton5 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        tablaHistoria = new javax.swing.JTabbedPane();
        panelTriaje = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtArterial = new javax.swing.JTextField();
        jSeparator5 = new javax.swing.JSeparator();
        jLabel6 = new javax.swing.JLabel();
        txtCardiaca = new javax.swing.JTextField();
        jSeparator6 = new javax.swing.JSeparator();
        jLabel7 = new javax.swing.JLabel();
        txtTemperatura = new javax.swing.JTextField();
        jSeparator7 = new javax.swing.JSeparator();
        jLabel8 = new javax.swing.JLabel();
        txtRespiratoria = new javax.swing.JTextField();
        jSeparator8 = new javax.swing.JSeparator();
        jSeparator9 = new javax.swing.JSeparator();
        jLabel9 = new javax.swing.JLabel();
        txtConsulta = new javax.swing.JTextField();
        jSeparator10 = new javax.swing.JSeparator();
        gifLabel = new javax.swing.JLabel();
        txtIds = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        panelAnamnesis = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        textAnamnesis = new javax.swing.JTextArea();
        panelExamenFisico = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        textFisico = new javax.swing.JTextArea();
        panelExamenAuxiliar = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        textAuxiliar = new javax.swing.JTextArea();
        panelDiagnostico = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jSeparator11 = new javax.swing.JSeparator();
        jScrollPane4 = new javax.swing.JScrollPane();
        textDescripcion = new javax.swing.JTextArea();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        jButton12 = new javax.swing.JButton();
        jButton19 = new javax.swing.JButton();
        panelfotos = new javax.swing.JPanel();
        label2 = new javax.swing.JLabel();
        label3 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        label1 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jButton11 = new javax.swing.JButton();
        jButton13 = new javax.swing.JButton();
        jButton14 = new javax.swing.JButton();
        jButton15 = new javax.swing.JButton();
        jButton16 = new javax.swing.JButton();
        jButton17 = new javax.swing.JButton();
        jButton18 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        jButton5.setText("jButton5");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        tablaHistoria.setBackground(new java.awt.Color(255, 255, 255));

        panelTriaje.setBackground(new java.awt.Color(255, 255, 255));

        jLabel5.setText("Frecuencia Cardiaca (F/C)");

        txtArterial.setBorder(null);

        jLabel6.setText("Presion Arterial  (P/A)");

        txtCardiaca.setBorder(null);

        jLabel7.setText("Frecuencia Respiratoria (F/R)");

        txtTemperatura.setBorder(null);

        jLabel8.setText("Temperatura (T°)");

        txtRespiratoria.setBorder(null);

        jLabel9.setText("Motivo de Consulta");

        txtConsulta.setBorder(null);

        txtIds.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdsActionPerformed(evt);
            }
        });

        jLabel1.setText("N° Histo");

        javax.swing.GroupLayout panelTriajeLayout = new javax.swing.GroupLayout(panelTriaje);
        panelTriaje.setLayout(panelTriajeLayout);
        panelTriajeLayout.setHorizontalGroup(
            panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTriajeLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTriajeLayout.createSequentialGroup()
                        .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(panelTriajeLayout.createSequentialGroup()
                                .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(panelTriajeLayout.createSequentialGroup()
                                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(22, 22, 22))
                                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jSeparator5)
                                    .addComponent(txtCardiaca)
                                    .addComponent(jSeparator6)
                                    .addComponent(txtArterial))
                                .addGap(15, 15, 15))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelTriajeLayout.createSequentialGroup()
                                .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jSeparator9)
                                    .addComponent(jSeparator8)
                                    .addComponent(txtTemperatura)
                                    .addComponent(txtRespiratoria)
                                    .addGroup(panelTriajeLayout.createSequentialGroup()
                                        .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGap(47, 47, 47)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 1, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)))
                        .addGap(143, 143, 143)
                        .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelTriajeLayout.createSequentialGroup()
                                .addComponent(txtIds, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(gifLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel1))
                        .addGap(238, 238, 238))
                    .addGroup(panelTriajeLayout.createSequentialGroup()
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(716, 716, 716))
                    .addGroup(panelTriajeLayout.createSequentialGroup()
                        .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jSeparator10, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtConsulta, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 483, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        panelTriajeLayout.setVerticalGroup(
            panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTriajeLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTriajeLayout.createSequentialGroup()
                        .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtCardiaca, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIds, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtArterial, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7)
                        .addGap(10, 10, 10)
                        .addComponent(txtRespiratoria, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator9, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panelTriajeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelTriajeLayout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelTriajeLayout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel8)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTemperatura, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(gifLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator10, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        tablaHistoria.addTab("Triaje", panelTriaje);

        panelAnamnesis.setBackground(new java.awt.Color(255, 255, 255));

        textAnamnesis.setColumns(20);
        textAnamnesis.setRows(5);
        jScrollPane1.setViewportView(textAnamnesis);

        javax.swing.GroupLayout panelAnamnesisLayout = new javax.swing.GroupLayout(panelAnamnesis);
        panelAnamnesis.setLayout(panelAnamnesisLayout);
        panelAnamnesisLayout.setHorizontalGroup(
            panelAnamnesisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAnamnesisLayout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(247, Short.MAX_VALUE))
        );
        panelAnamnesisLayout.setVerticalGroup(
            panelAnamnesisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAnamnesisLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        tablaHistoria.addTab("Anamnesis", panelAnamnesis);

        panelExamenFisico.setBackground(new java.awt.Color(255, 255, 255));

        textFisico.setColumns(20);
        textFisico.setRows(5);
        jScrollPane2.setViewportView(textFisico);

        javax.swing.GroupLayout panelExamenFisicoLayout = new javax.swing.GroupLayout(panelExamenFisico);
        panelExamenFisico.setLayout(panelExamenFisicoLayout);
        panelExamenFisicoLayout.setHorizontalGroup(
            panelExamenFisicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelExamenFisicoLayout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(247, Short.MAX_VALUE))
        );
        panelExamenFisicoLayout.setVerticalGroup(
            panelExamenFisicoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelExamenFisicoLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        tablaHistoria.addTab("Examen Fisico", panelExamenFisico);

        panelExamenAuxiliar.setBackground(new java.awt.Color(255, 255, 255));

        textAuxiliar.setColumns(20);
        textAuxiliar.setRows(5);
        jScrollPane3.setViewportView(textAuxiliar);

        javax.swing.GroupLayout panelExamenAuxiliarLayout = new javax.swing.GroupLayout(panelExamenAuxiliar);
        panelExamenAuxiliar.setLayout(panelExamenAuxiliarLayout);
        panelExamenAuxiliarLayout.setHorizontalGroup(
            panelExamenAuxiliarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelExamenAuxiliarLayout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(247, Short.MAX_VALUE))
        );
        panelExamenAuxiliarLayout.setVerticalGroup(
            panelExamenAuxiliarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelExamenAuxiliarLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        tablaHistoria.addTab("ExamenAuxiliar", panelExamenAuxiliar);

        panelDiagnostico.setBackground(new java.awt.Color(255, 255, 255));

        jLabel10.setText("Codigo CIE");

        jLabel11.setText("Descripcion");

        textDescripcion.setColumns(20);
        textDescripcion.setRows(5);
        jScrollPane4.setViewportView(textDescripcion);

        jButton1.setBackground(new java.awt.Color(11, 54, 63));
        jButton1.setForeground(new java.awt.Color(204, 204, 204));
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/search-results_4563092 (1).png"))); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(11, 54, 63));
        jButton2.setFont(new java.awt.Font("Roboto Light", 0, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(204, 204, 204));
        jButton2.setText("LISTA DE DIAGNOSTICOS");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        tblDatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2"
            }
        ));
        jScrollPane5.setViewportView(tblDatos);

        jButton12.setBackground(new java.awt.Color(11, 54, 63));
        jButton12.setForeground(new java.awt.Color(204, 204, 204));
        jButton12.setText("AGREGAR");
        jButton12.setBorder(null);
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jButton19.setBackground(new java.awt.Color(11, 54, 63));
        jButton19.setFont(new java.awt.Font("Roboto Light", 0, 12)); // NOI18N
        jButton19.setForeground(new java.awt.Color(204, 204, 204));
        jButton19.setText("ELIMINAR");
        jButton19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton19ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDiagnosticoLayout = new javax.swing.GroupLayout(panelDiagnostico);
        panelDiagnostico.setLayout(panelDiagnosticoLayout);
        panelDiagnosticoLayout.setHorizontalGroup(
            panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                        .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jSeparator11, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCodigo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 68, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton12, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(76, 76, 76))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDiagnosticoLayout.createSequentialGroup()
                        .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(64, 64, 64))
                    .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton19, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 391, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(58, Short.MAX_VALUE))
        );
        panelDiagnosticoLayout.setVerticalGroup(
            panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(jLabel10)
                .addGap(12, 12, 12)
                .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                        .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtCodigo)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSeparator11, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addComponent(jLabel11)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane4))
                    .addGroup(panelDiagnosticoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelDiagnosticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton19, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(82, 82, 82))
        );

        tablaHistoria.addTab("Diagnostico", panelDiagnostico);

        panelfotos.setBackground(new java.awt.Color(255, 255, 255));

        jButton6.setText("ELIMINAR");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setText("ELIMINAR");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButton8.setText("ELIMINAR");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jButton9.setText("ELIMINAR");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton10.setText("ELIMINAR");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jButton11.setText("ELIMINAR");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jButton13.setText("AGREGAR");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jButton14.setText("AGREGAR");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        jButton15.setText("AGREGAR");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });

        jButton16.setText("AGREGAR");
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });

        jButton17.setText("AGREGAR");
        jButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton17ActionPerformed(evt);
            }
        });

        jButton18.setText("AGREGAR");
        jButton18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton18ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(11, 54, 63));
        jButton3.setFont(new java.awt.Font("Roboto Black", 0, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(204, 204, 204));
        jButton3.setText("GUARDAR");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelfotosLayout = new javax.swing.GroupLayout(panelfotos);
        panelfotos.setLayout(panelfotosLayout);
        panelfotosLayout.setHorizontalGroup(
            panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelfotosLayout.createSequentialGroup()
                .addGap(61, 61, 61)
                .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelfotosLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(label1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton13)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(label2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton14)))
                        .addGap(18, 18, 18)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(label3, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton15)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelfotosLayout.createSequentialGroup()
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton16)))
                        .addGap(18, 18, 18)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton17)))
                        .addGap(18, 18, 18)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(jButton9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton18)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton3))
                            .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(150, 150, 150))
        );
        panelfotosLayout.setVerticalGroup(
            panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelfotosLayout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelfotosLayout.createSequentialGroup()
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton6)
                            .addComponent(jButton7)
                            .addComponent(jButton8)
                            .addComponent(jButton13)
                            .addComponent(jButton14)
                            .addComponent(jButton15))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addComponent(label1, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelfotosLayout.createSequentialGroup()
                                .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(label3, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(label2, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(29, 29, 29)
                                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelfotosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9)
                    .addComponent(jButton10)
                    .addComponent(jButton11)
                    .addComponent(jButton16)
                    .addComponent(jButton17)
                    .addComponent(jButton18)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        tablaHistoria.addTab("Fotos", panelfotos);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tablaHistoria, javax.swing.GroupLayout.DEFAULT_SIZE, 852, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tablaHistoria, javax.swing.GroupLayout.DEFAULT_SIZE, 450, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(label1);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
        selectImagen(label1);

    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        // TODO add your handling code here:
        selectImagen(label2);
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        // TODO add your handling code here:
        selectImagen(label3);
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
        // TODO add your handling code here:
        selectImagen(jLabel14);
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        // TODO add your handling code here:
        selectImagen(jLabel15);
    }//GEN-LAST:event_jButton17ActionPerformed

    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        // TODO add your handling code here:
        selectImagen(jLabel17);
    }//GEN-LAST:event_jButton18ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(label2);
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(label3);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(jLabel14);
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(jLabel15);
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // TODO add your handling code here:
        eliminarImagen(jLabel17);
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:

        String codigo = txtCodigo.getText();
        boolean resp=BuscarDiagnost();

        boolean minusculas = false;

        for (char c : codigo.toCharArray()) {

            if (Character.isLowerCase(c)) {
                minusculas = true;
                break;
            }
        }
        if (minusculas) {

            JOptionPane.showMessageDialog(null, "Formato no valido,debe tener solo mayusculas   ejem[A001,A00X]");
        } else {

            if (resp == true) {

                AgregarTable();
                txtCodigo.setText("");
                textDescripcion.setText("");
                txtCodigo.requestFocus();

            }

        }


    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:

        diagnostico.setCita(this);
        diagnostico.setVisible(true);
        this.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        
        int opcion=JOptionPane.showConfirmDialog(null, "¿Quiere Guardar Consulta", "Confirmacion",JOptionPane.YES_NO_OPTION);
        
        
        if(opcion==JOptionPane.YES_OPTION){
            
            if (Validar().equals("")) {

            InsertarConsulta();

        } else {
            JOptionPane.showMessageDialog(null, "error en:" + Validar());
        }
            
        }else{
            
            JOptionPane.showMessageDialog(null, "Operacion Cancelada");
        }

        


    }//GEN-LAST:event_jButton3ActionPerformed

    private void txtIdsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdsActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
        // TODO add your handling code here:
        Eliminar();
    }//GEN-LAST:event_jButton19ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        BuscarDiagnostico();
    }//GEN-LAST:event_jButton1ActionPerformed

    public void Eliminar() {

        int filas = tblDatos.getSelectedRow();

        if (filas < 0) {
            JOptionPane.showMessageDialog(null, "Seleciones un registro");
        } else {

            model.removeRow(filas);
        }

    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel gifLabel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSeparator jSeparator10;
    private javax.swing.JSeparator jSeparator11;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JSeparator jSeparator9;
    private javax.swing.JLabel label1;
    private javax.swing.JLabel label2;
    private javax.swing.JLabel label3;
    private javax.swing.JPanel panelAnamnesis;
    private javax.swing.JPanel panelDiagnostico;
    private javax.swing.JPanel panelExamenAuxiliar;
    private javax.swing.JPanel panelExamenFisico;
    private javax.swing.JPanel panelTriaje;
    private javax.swing.JPanel panelfotos;
    private javax.swing.JTabbedPane tablaHistoria;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTextArea textAnamnesis;
    private javax.swing.JTextArea textAuxiliar;
    private javax.swing.JTextArea textDescripcion;
    private javax.swing.JTextArea textFisico;
    private javax.swing.JTextField txtArterial;
    private javax.swing.JTextField txtCardiaca;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtConsulta;
    private javax.swing.JTextField txtIds;
    private javax.swing.JTextField txtRespiratoria;
    private javax.swing.JTextField txtTemperatura;
    // End of variables declaration//GEN-END:variables
}
