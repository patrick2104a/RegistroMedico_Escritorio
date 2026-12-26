/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metodos;

import javax.swing.JPanel;
import java.awt.*;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 *
 * @author hp
 */
public class ImageLoaderPanel extends JPanel {
    
    private JPanel imagePanel; // Panel para las imágenes
    private JScrollPane scrollPane; // Contenedor con desplazamiento
    private JButton loadButton; // Botón para cargar imágenes

    public ImageLoaderPanel() {
        setLayout(new BorderLayout()); // Diseño principal

        // Crear el panel para mostrar imágenes
        imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(0, 3, 10, 10)); // Diseño de rejilla
        imagePanel.setBackground(Color.LIGHT_GRAY);

        // Contenedor con barra de desplazamiento
        scrollPane = new JScrollPane(imagePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Botón para cargar imágenes
        loadButton = new JButton("Cargar Imágenes");
        loadButton.addActionListener(e -> loadImages());

        // Agregar el botón y el panel al diseño
        add(loadButton, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    // Método para cargar imágenes desde un JFileChooser
    private void loadImages() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true); // Permitir selección múltiple
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY); // Solo archivos
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Archivos de imagen", "jpg", "jpeg", "png", "gif", "bmp"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            for (File file : selectedFiles) {
                if (isImageFile(file)) {
                    addImageToPanel(file);
                } else {
                    JOptionPane.showMessageDialog(this, "Archivo no es una imagen válida: " + file.getName(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // Método para agregar una imagen al panel
    private void addImageToPanel(File file) {
        try {
            ImageIcon originalIcon = new ImageIcon(file.getAbsolutePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH); // Redimensionar
            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setVerticalAlignment(SwingConstants.CENTER);
            imagePanel.add(imageLabel);
            imagePanel.revalidate(); // Actualizar el diseño
            imagePanel.repaint();
            scrollPane.revalidate();
            scrollPane.repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método para validar si el archivo es una imagen
    private boolean isImageFile(File file) {
        String[] validExtensions = { "jpg", "jpeg", "png", "gif", "bmp" };
        String fileName = file.getName().toLowerCase();
        for (String ext : validExtensions) {
            if (fileName.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
    
    
    
}
