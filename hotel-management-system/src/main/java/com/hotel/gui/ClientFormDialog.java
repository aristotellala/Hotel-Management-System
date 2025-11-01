package com.hotel.gui;

import com.hotel.dao.ClientDAO;
import com.hotel.model.Client;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;


public class ClientFormDialog extends JDialog {
    private final JTextField firstNameField = new JTextField(15);
    private final JTextField lastNameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField emailField = new JTextField(15);
    private final ClientDAO clientDAO = new ClientDAO();
    private Client client;
    private boolean saved = false;

    public ClientFormDialog(Frame owner) {
        this(owner, null);
    }

    public ClientFormDialog(Frame owner, Client client) {
        super(owner, true);
        this.client = client;
        setTitle(client == null ? "Add Client" : "Edit Client");
        setSize(350, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        form.add(firstNameField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        form.add(lastNameField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        form.add(phoneField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        form.add(emailField, gbc);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = new JButton("Cancel");
        JButton saveBtn = new JButton("Save");
        buttons.add(cancelBtn);
        buttons.add(saveBtn);
        add(buttons, BorderLayout.SOUTH);

        if (client != null) {
            firstNameField.setText(client.getFirstName());
            lastNameField.setText(client.getLastName());
            phoneField.setText(client.getPhone());
            emailField.setText(client.getEmail());
        }

        saveBtn.addActionListener(e -> saveClient());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void saveClient() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (client == null) {
                Client newClient = new Client();
                newClient.setFirstName(firstName);
                newClient.setLastName(lastName);
                newClient.setPhone(phone);
                newClient.setEmail(email);
                clientDAO.addClient(newClient);
            } else {
                client.setFirstName(firstName);
                client.setLastName(lastName);
                client.setPhone(phone);
                client.setEmail(email);
                clientDAO.updateClient(client);
            }
            saved = true;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving client: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}