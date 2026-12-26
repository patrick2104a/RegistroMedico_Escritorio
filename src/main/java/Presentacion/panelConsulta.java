/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Presentacion;

import Entidad.Consulta;
import Entidad.Datos;
import Entidad.DiagnosticoConsulta;
import Metodos.ListarConsultas;
import java.awt.BorderLayout;
import java.sql.Date;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author hp
 */
public class panelConsulta extends javax.swing.JPanel {

    DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

    };

    public int idconsulta;
    public String iddiagnostico;
    public String descripcion, buscarfecha;
    public List<String> diagnosticos = new ArrayList<>();
    protected ResultSet rs;
    Formato formato = new Formato();
    public String busqueda;

    /**
     * Creates new form panelConsulta
     */
    public panelConsulta() {
        initComponents();
        Columnas();
        Fechas();

    }

    public void Fechas() {
        cboDia.addItem("Seleccionar");
        cboMes.addItem("Seleccionar");
        cboAnio.addItem("Seleccionar");

        for (int i = 1; i < 32; i++) {
            cboDia.addItem("" + i);
        }

        String[] fecha = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

        for (String string : fecha) {

            cboMes.addItem(string);
        }

    }

    ////////////////////////////////////////////////////////////////////////////
    public void BuscarFecha(int id, String dia, String mes, String anio) {
        try {
            // Limpiar la tabla antes de agregar nuevos resultados
            model.setRowCount(0);

            Object filas[] = new Object[3];
            ListarConsultas lista = new ListarConsultas();
            ArrayList<Consulta> consul = lista.BuscarConsultas(id, dia, mes, anio);

            // Verificar si la lista está vacía
            if (consul.isEmpty()) {
                System.out.println("No se encontraron consultas para los filtros seleccionados.");
            }

            for (Consulta consulta : consul) {
                filas[0] = consulta.getId();
                filas[1] = consulta.getMotivo();
                filas[2] = consulta.getFecha();
                model.addRow(filas);
            }

            tbldatos.setModel(model);

        } catch (Exception e) {
            System.out.println("Error en listar consultas fromulario: " + e.getMessage());
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public void setFormato(Formato f) {

        this.formato = f;

    }

    public void Columnas() {

        model.addColumn("N°");
        model.addColumn("Motivo");
        model.addColumn("Fecha");
        tbldatos.setModel(model);

    }

    public void Mostrar(int id) {
        try {
            Date fe;
            Object filas[] = new Object[3];
            ListarConsultas lista = new ListarConsultas();
            ArrayList<Consulta> consul = lista.listarConsultas(id);
            Iterator ite = consul.iterator();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy"); // Formato para extraer solo el año
            Set<String> aniosUnicos = new HashSet<>(); // Para evitar duplicados

            while (ite.hasNext()) {
                Consulta consulta = (Consulta) ite.next();
                filas[0] = consulta.getId();
                filas[1] = consulta.getMotivo();
                filas[2] = consulta.getFecha();

                // Convertir la fecha a solo el año
                String anio = sdf.format(consulta.getFecha());

                // Si el año no ha sido agregado antes, lo añadimos al combo
                if (aniosUnicos.add(anio)) {
                    cboAnio.addItem(anio);
                }

                model.addRow(filas);
            }

            tbldatos.setModel(model);
        } catch (Exception e) {
            System.out.println("error en listar consultas 2:" + e.getMessage());
        }
    }

    ////////////////////////////////////////////////////////////////////////////
    public void MostrarFormatoConsulta(int id) {

        int idconsultas = 0, edad = 0;
        String documento = null, paciente = null, cardiaca = null, arterial = null, respiratoria = null, temperatura = null, motivo = null, anamnesis = null, fisico = null, auxiliar = null;
        Date fechaN = null, Fecha = null;

        try {

            ListarConsultas consulta = new ListarConsultas();
            ArrayList<Datos> dat = consulta.ListarConsultadiagnostico(id);
            Iterator ite = dat.iterator();

            while (ite.hasNext()) {

                Datos datos = new Datos();
                datos = (Datos) ite.next();
                idconsultas = datos.getIdconsulta();
                documento = datos.getIdentificacion();
                paciente = datos.getPaciente();
                edad = datos.getEdad();
                fechaN = datos.getFechaN();
                cardiaca = datos.getFc();
                arterial = datos.getPa();
                respiratoria = datos.getFr();
                temperatura = datos.getTem();
                motivo = datos.getMotivo();
                anamnesis = datos.getAnam();
                fisico = datos.getFisico();
                auxiliar = datos.getAuxiliar();
                Fecha = datos.getFecha();

            }

        } catch (Exception e) {
        }

        formato.MostrarDatos(idconsultas, documento, paciente, edad, fechaN, cardiaca, arterial, respiratoria, temperatura, motivo, anamnesis, fisico, auxiliar, Fecha, idconsultas);

    }

    public void Diagnosticos(int id) {

        try {

            ListarConsultas consulta = new ListarConsultas();
            ArrayList<DiagnosticoConsulta> diagnostico = consulta.listaDiagConsulta(id);
            diagnosticos.clear();

            for (DiagnosticoConsulta diag : diagnostico) {

                diagnosticos.add(diag.getIddiagnostico() + " " + diag.getDescripcion());

            }

        } catch (Exception e) {
            System.out.println("error al mostrar diagnostico:" + e.getMessage());
        }

        formato.MostrarDiagnostico(diagnosticos);

    }

    ////////////////////////////////////////////////////////////////////////////
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panconsulta = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbldatos = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cboDia = new javax.swing.JComboBox<>();
        cboMes = new javax.swing.JComboBox<>();
        cboAnio = new javax.swing.JComboBox<>();
        jButton3 = new javax.swing.JButton();

        panconsulta.setBackground(new java.awt.Color(255, 255, 255));

        tbldatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tbldatos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tbldatosMousePressed(evt);
            }
        });
        jScrollPane1.setViewportView(tbldatos);

        jPanel2.setBackground(new java.awt.Color(11, 54, 63));
        jPanel2.setForeground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Roboto Black", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(204, 204, 204));
        jLabel1.setText("Consultas");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel1)
                .addContainerGap(627, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addContainerGap())
        );

        jButton1.setBackground(new java.awt.Color(11, 54, 63));
        jButton1.setFont(new java.awt.Font("Roboto Black", 0, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(204, 204, 204));
        jButton1.setText("SALIR");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(11, 54, 63));
        jButton2.setFont(new java.awt.Font("Roboto Black", 0, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(204, 204, 204));
        jButton2.setText("VER");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel2.setText("Dia");

        jLabel3.setText(" Mes");

        jLabel4.setText("Año");

        cboAnio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboAnioActionPerformed(evt);
            }
        });

        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/folder_14465830.png"))); // NOI18N
        jButton3.setText("BUSCAR");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panconsultaLayout = new javax.swing.GroupLayout(panconsulta);
        panconsulta.setLayout(panconsultaLayout);
        panconsultaLayout.setHorizontalGroup(
            panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panconsultaLayout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 87, Short.MAX_VALUE))
            .addGroup(panconsultaLayout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panconsultaLayout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cboDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboMes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton3)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(130, 130, 130))
        );
        panconsultaLayout.setVerticalGroup(
            panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panconsultaLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panconsultaLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panconsultaLayout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(panconsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(cboDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboMes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cboAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3)
                            .addComponent(jLabel2))
                        .addGap(22, 22, 22)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 26, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panconsulta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panconsulta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        Historias pa = new Historias();

        panconsulta.removeAll();
        panconsulta.setLayout(new BorderLayout());
        panconsulta.add(pa, BorderLayout.CENTER);
        panconsulta.revalidate();
        panconsulta.repaint();

    }//GEN-LAST:event_jButton1ActionPerformed

    private void tbldatosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbldatosMousePressed
        // TODO add your handling code here:

        int filas = tbldatos.getSelectedRow();

        if (filas < 0) {
            JOptionPane.showMessageDialog(null, "no selecciono");

        } else {

            idconsulta = Integer.parseInt(tbldatos.getValueAt(filas, 0).toString());

        }


    }//GEN-LAST:event_tbldatosMousePressed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:

        int Filas = tbldatos.getSelectedRow();
        if (Filas < 0) {

            JOptionPane.showMessageDialog(null, "Selecciones un registro");
        } else {

            formato.setConsulta(this);
            formato.setVisible(true);
            this.setVisible(true);
            MostrarFormatoConsulta(idconsulta);
            Diagnosticos(idconsulta);

        }


    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:

        // Obtener valores del JComboBox
        String dia = (cboDia.getSelectedIndex() > 0) ? String.format("%02d", Integer.parseInt(cboDia.getSelectedItem().toString())) : null;
        String mes = (cboMes.getSelectedIndex() > 0) ? String.format("%02d", cboMes.getSelectedIndex()) : null;
        String anio = (cboAnio.getSelectedIndex() > 0) ? (String) cboAnio.getSelectedItem() : null;

        // Mostrar los valores en consola para depuración
        System.out.println("Día: " + dia + ", Mes: " + mes + ", Año: " + anio);

        // Llamar al método BuscarFecha() con estos valores
        Historias h = new Historias();

        int id = h.idhistoria;
        BuscarFecha(id, dia, mes, anio);

    }//GEN-LAST:event_jButton3ActionPerformed

    private void cboAnioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboAnioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboAnioActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cboAnio;
    private javax.swing.JComboBox<String> cboDia;
    private javax.swing.JComboBox<String> cboMes;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panconsulta;
    private javax.swing.JTable tbldatos;
    // End of variables declaration//GEN-END:variables
}
