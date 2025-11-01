package com.hotel.gui;

import com.hotel.dao.ClientDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Client;
import com.hotel.model.Reservation;
import com.hotel.model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;


public class GuestFrame extends JFrame {
    private final JTextField firstNameField = new JTextField(15);
    private final JTextField lastNameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField emailField = new JTextField(15);
    private final JSpinner checkInSpinner;
    private final JSpinner checkOutSpinner;
    private final DefaultTableModel tableModel;
    private final JTable roomTable;

    private final RoomDAO roomDAO = new RoomDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public GuestFrame() {
        setTitle("Guest Booking - Hotel Management System");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Left panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Check-in:"), gbc);
        gbc.gridx = 1;
        checkInSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor checkInEditor = new JSpinner.DateEditor(checkInSpinner, "yyyy-MM-dd");
        checkInSpinner.setEditor(checkInEditor);
        formPanel.add(checkInSpinner, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Check-out:"), gbc);
        gbc.gridx = 1;
        checkOutSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor checkOutEditor = new JSpinner.DateEditor(checkOutSpinner, "yyyy-MM-dd");
        checkOutSpinner.setEditor(checkOutEditor);
        formPanel.add(checkOutSpinner, gbc);
        row++;


        JButton loadRoomsButton = new JButton("Shiko Dhomat");
        loadRoomsButton.setBackground(new Color(52, 152, 219));
        loadRoomsButton.setForeground(Color.WHITE);
        loadRoomsButton.addActionListener(e -> loadAvailableRooms());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(loadRoomsButton, gbc);
        row++;


        JButton bookButton = new JButton("Rezervo");
        bookButton.setBackground(new Color(46, 204, 113));
        bookButton.setForeground(Color.WHITE);
        bookButton.addActionListener(e -> bookSelectedRoom());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(bookButton, gbc);


        String[] columns = {"ID", "Number", "Type", "Capacity", "Price", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        };
        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(roomTable);

        add(formPanel, BorderLayout.WEST);
        add(tableScroll, BorderLayout.CENTER);
    }


    private void loadAvailableRooms() {
        try {
            List<Room> rooms = roomDAO.getAvailableRooms();
            tableModel.setRowCount(0);
            for (Room r : rooms) {
                tableModel.addRow(new Object[]{r.getId(), r.getNumber(), r.getType(), r.getCapacity(), r.getPrice(), r.isAvailable()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading rooms: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void bookSelectedRoom() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Ju lutem zgjidhni nje dhome.", "Nuk ka zgjedhje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ju lutem plotesoni te gjitha fushat.", "Te dhenat jane te nevojshme", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Date checkInDate = (Date) checkInSpinner.getValue();
            Date checkOutDate = (Date) checkOutSpinner.getValue();
            LocalDate checkIn = checkInDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate checkOut = checkOutDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            if (!checkOut.isAfter(checkIn)) {
                JOptionPane.showMessageDialog(this, "Data e check-out duhet te jete me vone se data e check-in.", "Data e pavlefshme", JOptionPane.WARNING_MESSAGE);
                return;
            }


            Client client = new Client();
            client.setFirstName(firstName);
            client.setLastName(lastName);
            client.setPhone(phone);
            client.setEmail(email);
            int clientId = clientDAO.addClient(client);


            int roomId = (int) tableModel.getValueAt(selectedRow, 0);
            double pricePerNight = (double) tableModel.getValueAt(selectedRow, 4);
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalPrice = pricePerNight * nights;

            Reservation reservation = new Reservation();
            reservation.setRoomId(roomId);
            reservation.setClientId(clientId);
            reservation.setCheckIn(checkIn);
            reservation.setCheckOut(checkOut);
            reservation.setTotalPrice(totalPrice);

            reservationDAO.addReservation(reservation);

            JOptionPane.showMessageDialog(this, "Rezervimi u krye me sukses!\nTotali: " + totalPrice, "Sukses", JOptionPane.INFORMATION_MESSAGE);

            loadAvailableRooms();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error while booking: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}