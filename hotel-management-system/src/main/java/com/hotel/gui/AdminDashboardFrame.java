package com.hotel.gui;

import com.hotel.dao.ClientDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Admin;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;


public class AdminDashboardFrame extends JFrame {
    private final Admin admin;
    private final RoomDAO roomDAO = new RoomDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    public AdminDashboardFrame(Admin admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getUsername());
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sidebar navigation
        JPanel sideBar = new JPanel();
        sideBar.setBackground(new Color(44, 62, 80));
        sideBar.setLayout(new GridLayout(0, 1));
        sideBar.setPreferredSize(new Dimension(200, 700));
        String[] navItems = {"Dashboard", "Rooms", "Clients", "Reservations"};
        for (String item : navItems) {
            JButton btn = new JButton(item);
            btn.setFocusPainted(false);
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(52, 73, 94));
            btn.setBorderPainted(false);
            btn.setFont(btn.getFont().deriveFont(Font.BOLD, 14f));
            btn.addActionListener(e -> showPanel(item));
            sideBar.add(btn);
        }


        buildDashboardPanel();
        buildRoomManagementPanel();
        buildClientManagementPanel();
        buildReservationManagementPanel();

        add(sideBar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void showPanel(String name) {
        cardLayout.show(mainPanel, name);
    }


     // Main dashboard qe tregon statistikat

    private void buildDashboardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header label
        JLabel header = new JLabel("Dashboard", SwingConstants.LEFT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(header, BorderLayout.NORTH);

        // Summary cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        try {
            int totalRooms = roomDAO.countRooms();
            int availableRooms = roomDAO.countAvailableRooms();
            int totalReservations = reservationDAO.countReservations();
            int totalClients = clientDAO.countClients();
            cardsPanel.add(createSummaryCard("Total Rooms", totalRooms, new Color(52, 152, 219)));
            cardsPanel.add(createSummaryCard("Available Rooms", availableRooms, new Color(46, 204, 113)));
            cardsPanel.add(createSummaryCard("Reservations", totalReservations, new Color(241, 196, 15)));
            cardsPanel.add(createSummaryCard("Clients", totalClients, new Color(231, 76, 60)));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        panel.add(cardsPanel, BorderLayout.CENTER);


        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createTitledBorder("Rooms by Type"));
        try {
            List<Object[]> data = roomDAO.countRoomsByType();
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            for (Object[] entry : data) {
                String type = (String) entry[0];
                int count = (Integer) entry[1];
                dataset.addValue(count, type, "Rooms");
            }

            JFreeChart barChart = ChartFactory.createBarChart(
                    "Room Type Distribution",
                    "Room Type",
                    "Number of Rooms",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true, true, false);
            ChartPanel chartPanel = new ChartPanel(barChart);
            chartPanel.setPreferredSize(new Dimension(500, 300));
            chartContainer.add(chartPanel, BorderLayout.CENTER);
        } catch (SQLException ex) {
            chartContainer.add(new JLabel("Unable to load chart: " + ex.getMessage()), BorderLayout.CENTER);
        }
        panel.add(chartContainer, BorderLayout.SOUTH);

        mainPanel.add(panel, "Dashboard");
    }

    private JPanel createSummaryCard(String title, int value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel valueLabel = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 28f));
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.PLAIN, 14f));
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        return card;
    }

    //Room management

    private void buildRoomManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Manage Rooms", SwingConstants.LEFT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(header, BorderLayout.NORTH);

        // Table of rooms
        String[] columns = {"ID", "Number", "Type", "Capacity", "Price", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        loadRoomsIntoTable(model);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        // CRUD controls

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Room");
        JButton editBtn = new JButton("Edit Room");
        JButton deleteBtn = new JButton("Delete Room");
        controls.add(addBtn);
        controls.add(editBtn);
        controls.add(deleteBtn);
        panel.add(controls, BorderLayout.SOUTH);


        addBtn.addActionListener(e -> {
            RoomFormDialog dialog = new RoomFormDialog(this);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadRoomsIntoTable(model);
                refreshDashboardMetrics();
            }
        });
        // Edit room
        editBtn.addActionListener(e -> {
            int rowIndex = table.getSelectedRow();
            if (rowIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a room to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) model.getValueAt(rowIndex, 0);
            try {
                Room room = roomDAO.getRoomById(id);
                RoomFormDialog dialog = new RoomFormDialog(this, room);
                dialog.setVisible(true);
                if (dialog.isSaved()) {
                    loadRoomsIntoTable(model);
                    refreshDashboardMetrics();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading room: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        // Delete room
        deleteBtn.addActionListener(e -> {
            int rowIndex = table.getSelectedRow();
            if (rowIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a room to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) model.getValueAt(rowIndex, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this room?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    roomDAO.deleteRoom(id);
                    loadRoomsIntoTable(model);
                    refreshDashboardMetrics();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting room: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        mainPanel.add(panel, "Rooms");
    }

    private void loadRoomsIntoTable(DefaultTableModel model) {
        try {
            List<Room> rooms = roomDAO.getAllRooms();
            model.setRowCount(0);
            for (Room r : rooms) {
                model.addRow(new Object[]{r.getId(), r.getNumber(), r.getType(), r.getCapacity(), r.getPrice(), r.isAvailable()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading rooms: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void buildClientManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel header = new JLabel("Manage Clients", SwingConstants.LEFT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(header, BorderLayout.NORTH);
        String[] columns = {"ID", "First Name", "Last Name", "Phone", "Email"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        loadClientsIntoTable(model);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Client");
        JButton editBtn = new JButton("Edit Client");
        JButton deleteBtn = new JButton("Delete Client");
        controls.add(addBtn);
        controls.add(editBtn);
        controls.add(deleteBtn);
        panel.add(controls, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            ClientFormDialog dialog = new ClientFormDialog(this);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadClientsIntoTable(model);
                refreshDashboardMetrics();
            }
        });
        editBtn.addActionListener(e -> {
            int rowIndex = table.getSelectedRow();
            if (rowIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a client to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) model.getValueAt(rowIndex, 0);
            try {
                com.hotel.model.Client client = clientDAO.getClientById(id);
                ClientFormDialog dialog = new ClientFormDialog(this, client);
                dialog.setVisible(true);
                if (dialog.isSaved()) {
                    loadClientsIntoTable(model);
                    refreshDashboardMetrics();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading client: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        deleteBtn.addActionListener(e -> {
            int rowIndex = table.getSelectedRow();
            if (rowIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a client to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) model.getValueAt(rowIndex, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this client?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    clientDAO.deleteClient(id);
                    loadClientsIntoTable(model);
                    refreshDashboardMetrics();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting client: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        mainPanel.add(panel, "Clients");
    }

    private void loadClientsIntoTable(DefaultTableModel model) {
        try {
            java.util.List<com.hotel.model.Client> clients = clientDAO.getAllClients();
            model.setRowCount(0);
            for (com.hotel.model.Client c : clients) {
                model.addRow(new Object[]{c.getId(), c.getFirstName(), c.getLastName(), c.getPhone(), c.getEmail()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading clients: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void buildReservationManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel header = new JLabel("Manage Reservations", SwingConstants.LEFT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(header, BorderLayout.NORTH);
        String[] columns = {"ID", "Room ID", "Client ID", "Check-in", "Check-out", "Total Price"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        loadReservationsIntoTable(model);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton cancelBtn = new JButton("Cancel Reservation");
        controls.add(cancelBtn);
        panel.add(controls, BorderLayout.SOUTH);
        cancelBtn.addActionListener(e -> {
            int rowIndex = table.getSelectedRow();
            if (rowIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a reservation to cancel.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) model.getValueAt(rowIndex, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this reservation?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    reservationDAO.deleteReservation(id);
                    loadReservationsIntoTable(model);
                    refreshDashboardMetrics();

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error cancelling reservation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        mainPanel.add(panel, "Reservations");
    }

    private void loadReservationsIntoTable(DefaultTableModel model) {
        try {
            java.util.List<Reservation> reservations = reservationDAO.getAllReservations();
            model.setRowCount(0);
            for (com.hotel.model.Reservation r : reservations) {
                model.addRow(new Object[]{r.getId(), r.getRoomId(), r.getClientId(), r.getCheckIn(), r.getCheckOut(), r.getTotalPrice()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading reservations: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void refreshDashboardMetrics() {
        mainPanel.remove(mainPanel.getComponent(0));
        buildDashboardPanel();
        mainPanel.revalidate();
        mainPanel.repaint();
    }
}