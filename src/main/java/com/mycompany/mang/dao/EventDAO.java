    package com.mycompany.mang.dao;

import com.mycompany.mang.model.Event;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {

    public void createEvent(String type, String description, String mac, String ip) {
        String sql = "INSERT INTO events (event_type, description, device_mac, device_ip, timestamp) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type);
            stmt.setString(2, description);
            stmt.setString(3, mac);
            stmt.setString(4, ip);
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Event> getRecentEvents(int limit) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY timestamp DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Event event = new Event();
                event.setId(rs.getInt("id"));
                event.setEventType(rs.getString("event_type"));
                event.setDescription(rs.getString("description"));
                event.setDeviceMac(rs.getString("device_mac"));
                event.setDeviceIp(rs.getString("device_ip"));
                event.setTimestamp(rs.getTimestamp("timestamp"));
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }
}




