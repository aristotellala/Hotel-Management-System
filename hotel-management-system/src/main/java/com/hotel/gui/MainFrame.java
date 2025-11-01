package com.hotel.gui;

import javax.swing.*;
import java.awt.*;


public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Hotel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(new Color(52, 152, 219)); // blue
        header.setPreferredSize(new Dimension(600, 80));
        JLabel titleLabel = new JLabel("Hotel Management System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        header.add(titleLabel);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JButton guestButton = createMenuButton("Guest", new Color(46, 204, 113));
        JButton adminButton = createMenuButton("Admin", new Color(231, 76, 60));

        guestButton.addActionListener(e -> {
            GuestFrame guestFrame = new GuestFrame();
            guestFrame.setVisible(true);

        });
        adminButton.addActionListener(e -> {
            AdminLoginFrame loginFrame = new AdminLoginFrame();
            loginFrame.setVisible(true);
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(guestButton, gbc);
        gbc.gridx = 1;
        centerPanel.add(adminButton, gbc);

        add(header, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
        button.setPreferredSize(new Dimension(200, 100));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }
}