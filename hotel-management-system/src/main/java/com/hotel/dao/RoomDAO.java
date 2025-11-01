package com.hotel.dao;

import com.hotel.database.DatabaseConnection;
import com.hotel.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class RoomDAO {

    public List<Room> getAllRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT id, number, type, capacity, price, available FROM Rooms";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setNumber(rs.getString("number"));
                room.setType(rs.getString("type"));
                room.setCapacity(rs.getInt("capacity"));
                room.setPrice(rs.getDouble("price"));
                room.setAvailable(rs.getBoolean("available"));
                rooms.add(room);
            }
        }
        return rooms;
    }


    public List<Room> getAvailableRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT id, number, type, capacity, price, available FROM Rooms WHERE available = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Room room = new Room();
                room.setId(rs.getInt("id"));
                room.setNumber(rs.getString("number"));
                room.setType(rs.getString("type"));
                room.setCapacity(rs.getInt("capacity"));
                room.setPrice(rs.getDouble("price"));
                room.setAvailable(rs.getBoolean("available"));
                rooms.add(room);
            }
        }
        return rooms;
    }


    public int addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO Rooms (number, type, capacity, price, available) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, room.getNumber());
            stmt.setString(2, room.getType());
            stmt.setInt(3, room.getCapacity());
            stmt.setDouble(4, room.getPrice());
            stmt.setBoolean(5, room.isAvailable());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }


    public void updateRoom(Room room) throws SQLException {
        String sql = "UPDATE Rooms SET number = ?, type = ?, capacity = ?, price = ?, available = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, room.getNumber());
            stmt.setString(2, room.getType());
            stmt.setInt(3, room.getCapacity());
            stmt.setDouble(4, room.getPrice());
            stmt.setBoolean(5, room.isAvailable());
            stmt.setInt(6, room.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteRoom(int id) throws SQLException {
        String sql = "DELETE FROM Rooms WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }


    public Room getRoomById(int id) throws SQLException {
        String sql = "SELECT id, number, type, capacity, price, available FROM Rooms WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Room room = new Room();
                    room.setId(rs.getInt("id"));
                    room.setNumber(rs.getString("number"));
                    room.setType(rs.getString("type"));
                    room.setCapacity(rs.getInt("capacity"));
                    room.setPrice(rs.getDouble("price"));
                    room.setAvailable(rs.getBoolean("available"));
                    return room;
                }
            }
        }
        return null;
    }


    public int countRooms() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Rooms";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }


    public int countAvailableRooms() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Rooms WHERE available = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }


    public List<Object[]> countRoomsByType() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT type, COUNT(*) AS total FROM Rooms GROUP BY type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String type = rs.getString("type");
                int total = rs.getInt("total");
                list.add(new Object[]{type, total});
            }
        }
        return list;
    }
}