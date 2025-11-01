package com.hotel.main;

import com.formdev.flatlaf.FlatLightLaf;
import com.hotel.gui.MainFrame;

import javax.swing.*;

/**
 * Klasa kryesore e cila hap MainFrame ku perdoruesi do te zgjedhe rolin e tij
 */
public class Main {
    public static void main(String[] args) {

        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Dicka shkoi keq");
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}