package com.hotel.gui;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;


public class RoomFormDialog extends JDialog {
    private final JTextField numberField = new JTextField(15);
    private final JComboBox<String> typeCombo;
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(50.0, 0.0, 10000.0, 10.0));
    private final JCheckBox availableCheckBox = new JCheckBox("Available");
    private final RoomDAO roomDAO = new RoomDAO();
    private boolean saved = false;
    private Room room;

    public RoomFormDialog(Frame owner) {
        this(owner, null);
    }

    public RoomFormDialog(Frame owner, Room room) {
        super(owner, true);
        this.room = room;
        setTitle(room == null ? "Add Room" : "Edit Room");
        setSize(350, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        String[] types = {"Standard", "Deluxe", "Suite"};
        typeCombo = new JComboBox<>(types);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Number:"), gbc);
        gbc.gridx = 1;
        form.add(numberField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        form.add(typeCombo, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        form.add(capacitySpinner, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        form.add(priceSpinner, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Available:"), gbc);
        gbc.gridx = 1;
        form.add(availableCheckBox, gbc);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        buttons.add(cancelBtn);
        buttons.add(saveBtn);
        add(buttons, BorderLayout.SOUTH);

        if (room != null) {
            numberField.setText(room.getNumber());
            typeCombo.setSelectedItem(room.getType());
            capacitySpinner.setValue(room.getCapacity());
            priceSpinner.setValue(room.getPrice());
            availableCheckBox.setSelected(room.isAvailable());
        } else {
            availableCheckBox.setSelected(true);
        }

        saveBtn.addActionListener(e -> saveRoom());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void saveRoom() {
        String number = numberField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();
        int capacity = (Integer) capacitySpinner.getValue();
        double price = (Double) priceSpinner.getValue();
        boolean available = availableCheckBox.isSelected();
        if (number.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Number is required.", "Missing Field", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (room == null) {
                Room newRoom = new Room();
                newRoom.setNumber(number);
                newRoom.setType(type);
                newRoom.setCapacity(capacity);
                newRoom.setPrice(price);
                newRoom.setAvailable(available);
                roomDAO.addRoom(newRoom);
            } else {
                room.setNumber(number);
                room.setType(type);
                room.setCapacity(capacity);
                room.setPrice(price);
                room.setAvailable(available);
                roomDAO.updateRoom(room);
            }
            saved = true;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving room: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}