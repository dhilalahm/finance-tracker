package com.dhilal.financetracker;

import com.dhilal.financetracker.ui.MainFrame;
import com.dhilal.financetracker.util.Database;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        try {
            Database.initialize();
            new MainFrame().setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not open the database: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}