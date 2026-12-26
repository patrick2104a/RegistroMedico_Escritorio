/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectofinalregistro;

import Presentacion.Login;
import com.formdev.flatlaf.FlatLightLaf;

/**
 *
 * @author hp
 */
public class ProyectoFinalRegistro {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
        FlatLightLaf.setup();
          java.awt.EventQueue.invokeLater(()->{
            
            new Login().setVisible(true);
        });
        
      
        
    }
}
