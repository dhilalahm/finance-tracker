package com.dhilal.financetracker.ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Personal Finance Tracker");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", createPlaceholder("Your statistics will appear here"));
        tabs.addTab("Transactions", createPlaceholder("Your transactions will appear here"));
        tabs.addTab("Budgets", createPlaceholder("Your budgets will appear here"));
        add(tabs, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 500));
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private JPanel createPlaceholder(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(text, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}