package com.hotel.dao;

import com.hotel.database.DatabaseConnection;
import com.hotel.model.Reservation;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ReservationDAO {


    public List<Reservation> getAllReservations() throws SQLException {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT id, roomId, clientId, checkIn, checkOut, totalPrice FROM Reservations";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setRoomId(rs.getInt("roomId"));
                reservation.setClientId(rs.getInt("clientId"));
                reservation.setCheckIn(rs.getDate("checkIn").toLocalDate());
                reservation.setCheckOut(rs.getDate("checkOut").toLocalDate());
                reservation.setTotalPrice(rs.getDouble("totalPrice"));
                list.add(reservation);
            }
        }
        return list;
    }


    public int addReservation(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO Reservations (roomId, clientId, checkIn, checkOut, totalPrice) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Turn off auto-commit to allow atomic update of reservation and room
            conn.setAutoCommit(false);
            int generatedId = -1;
            try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, reservation.getRoomId());
                stmt.setInt(2, reservation.getClientId());
                stmt.setDate(3, Date.valueOf(reservation.getCheckIn()));
                stmt.setDate(4, Date.valueOf(reservation.getCheckOut()));
                stmt.setDouble(5, reservation.getTotalPrice());
                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }

            String updateRoom = "UPDATE Rooms SET available = 0 WHERE id = ?";
            try (PreparedStatement stmt2 = conn.prepareStatement(updateRoom)) {
                stmt2.setInt(1, reservation.getRoomId());
                stmt2.executeUpdate();
            }
            conn.commit();
            return generatedId;
        }
    }


    public void deleteReservation(int id) throws SQLException {
        String findRoomId = "SELECT roomId FROM Reservations WHERE id = ?";
        String deleteReservation = "DELETE FROM Reservations WHERE id = ?";
        String updateRoom = "UPDATE Rooms SET available = 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            int roomId = -1;

            try (PreparedStatement stmt = conn.prepareStatement(findRoomId)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        roomId = rs.getInt("roomId");
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(deleteReservation)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            if (roomId != -1) {
                try (PreparedStatement stmt = conn.prepareStatement(updateRoom)) {
                    stmt.setInt(1, roomId);
                    stmt.executeUpdate();
                }
            }
            conn.commit();
        }
    }


    public int countReservations() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Reservations";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }
}