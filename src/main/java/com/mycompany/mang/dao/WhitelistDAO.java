package com.mycompany.mang.dao;

import com.mycompany.mang.model.Whitelist;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WhitelistDAO {

    public void addToWhitelist(String macAddress, String deviceName, String addedBy) {
        String sql = "INSERT INTO whitelist (mac_address, device_name, added_by, added_at) "
                + "VALUES (?, ?, ?, NOW()) "
                + "ON DUPLICATE KEY UPDATE device_name = VALUES(device_name), "
                + "added_by = VALUES(added_by), added_at = NOW()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, macAddress);
            stmt.setString(2, deviceName);
            stmt.setString(3, addedBy);
            stmt.executeUpdate();

            String updateDeviceSql = "UPDATE devices SET is_whitelisted = TRUE WHERE mac_address = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateDeviceSql)) {
                updateStmt.setString(1, macAddress);
                updateStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeFromWhitelist(String macAddress) {
        String sql = "DELETE FROM whitelist WHERE mac_address = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, macAddress);
            stmt.executeUpdate();

            String updateDeviceSql = "UPDATE devices SET is_whitelisted = FALSE WHERE mac_address = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateDeviceSql)) {
                updateStmt.setString(1, macAddress);
                updateStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isWhitelisted(String macAddress) {
        String sql = "SELECT COUNT(*) FROM whitelist WHERE mac_address = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, macAddress);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Whitelist> getAllWhitelist() {
        List<Whitelist> list = new ArrayList<>();
        String sql = "SELECT * FROM whitelist ORDER BY added_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Whitelist item = new Whitelist();
                item.setId(rs.getInt("id"));
                item.setMacAddress(rs.getString("mac_address"));
                item.setDeviceName(rs.getString("device_name"));
                item.setAddedBy(rs.getString("added_by"));
                item.setAddedAt(rs.getTimestamp("added_at"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}




