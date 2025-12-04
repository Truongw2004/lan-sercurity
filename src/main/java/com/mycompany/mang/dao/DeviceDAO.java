package com.mycompany.mang.dao;

import com.mycompany.mang.model.Device;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAO {

    public void saveOrUpdateDevice(Device device) {
        String checkSql = "SELECT id, first_seen, is_whitelisted FROM devices WHERE mac_address = ?";
        Timestamp existingFirstSeen = null;
        Boolean existingWhitelisted = null;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, device.getMacAddress());
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                existingFirstSeen = rs.getTimestamp("first_seen");
                existingWhitelisted = rs.getBoolean("is_whitelisted");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        Timestamp firstSeenToUse = existingFirstSeen != null ? existingFirstSeen : device.getFirstSeen();
        boolean whitelistedToUse = device.isWhitelisted();
        if (existingWhitelisted != null && existingWhitelisted) {
            whitelistedToUse = true;
        }

        String sql = "INSERT INTO devices (ip_address, mac_address, hostname, vendor, is_whitelisted, "
                + "is_online, first_seen, last_seen) VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE ip_address = VALUES(ip_address), "
                + "hostname = VALUES(hostname), vendor = VALUES(vendor), "
                + "is_whitelisted = ?, is_online = VALUES(is_online), last_seen = VALUES(last_seen)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, device.getIpAddress());
            stmt.setString(2, device.getMacAddress());
            stmt.setString(3, device.getHostname());
            stmt.setString(4, device.getVendor());
            stmt.setBoolean(5, whitelistedToUse);
            stmt.setBoolean(6, device.isOnline());
            stmt.setTimestamp(7, firstSeenToUse);
            stmt.setTimestamp(8, device.getLastSeen());
            stmt.setBoolean(9, whitelistedToUse);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Device getDeviceByMac(String macAddress) {
        String sql = "SELECT * FROM devices WHERE mac_address = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, macAddress);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapDevice(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Device> getAllDevices() {
        List<Device> devices = new ArrayList<>();
        String sql = "SELECT * FROM devices ORDER BY last_seen DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                devices.add(mapDevice(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return devices;
    }

    public List<Device> getUnauthorizedDevices() {
        List<Device> devices = new ArrayList<>();
        String sql = "SELECT * FROM devices "
                + "WHERE is_whitelisted = FALSE AND is_online = TRUE "
                + "ORDER BY last_seen DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                devices.add(mapDevice(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return devices;
    }

    public void markAllDevicesOffline() {
        String sql = "UPDATE devices SET is_online = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteOfflineDevicesOlderThan(int minutes) {
        String sql = "DELETE FROM devices WHERE is_online = FALSE AND last_seen < (NOW() - INTERVAL ? MINUTE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, minutes);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Xóa tất cả thiết bị không có trong danh sách MAC addresses được cung cấp
     * Chỉ giữ lại thiết bị được quét trong lần quét hiện tại
     */
    public void deleteDevicesNotInList(List<String> macAddresses) {
        if (macAddresses == null || macAddresses.isEmpty()) {
            // Nếu không có thiết bị nào được quét, xóa tất cả
            String sql = "DELETE FROM devices";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return;
        }
        
        // Tạo placeholders cho IN clause
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < macAddresses.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        
        String sql = "DELETE FROM devices WHERE mac_address NOT IN (" + placeholders.toString() + ")";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < macAddresses.size(); i++) {
                stmt.setString(i + 1, macAddresses.get(i));
            }
            int deleted = stmt.executeUpdate();
            System.out.println("[DeviceDAO] Đã xóa " + deleted + " thiết bị không được quét lại");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateWhitelistStatus(String macAddress, boolean whitelisted) {
        String sql = "UPDATE devices SET is_whitelisted = ? WHERE mac_address = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, whitelisted);
            stmt.setString(2, macAddress);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getTotalDeviceCount() {
        return countByQuery("SELECT COUNT(*) FROM devices");
    }

    public int getOnlineDeviceCount() {
        return countByQuery("SELECT COUNT(*) FROM devices WHERE is_online = TRUE");
    }

    public int getWhitelistedDeviceCount() {
        return countByQuery("SELECT COUNT(*) FROM devices WHERE is_whitelisted = TRUE");
    }

    public int getUnauthorizedDeviceCount() {
        return countByQuery("SELECT COUNT(*) FROM devices WHERE is_whitelisted = FALSE AND is_online = TRUE");
    }

    private int countByQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Device mapDevice(ResultSet rs) throws SQLException {
        Device device = new Device();
        device.setId(rs.getInt("id"));
        device.setIpAddress(rs.getString("ip_address"));
        device.setMacAddress(rs.getString("mac_address"));
        device.setHostname(rs.getString("hostname"));
        device.setVendor(rs.getString("vendor"));
        device.setWhitelisted(rs.getBoolean("is_whitelisted"));
        device.setOnline(rs.getBoolean("is_online"));
        device.setFirstSeen(rs.getTimestamp("first_seen"));
        device.setLastSeen(rs.getTimestamp("last_seen"));
        return device;
    }
}

