package com.mycompany.mang.servlet;

import com.mycompany.mang.dao.DeviceDAO;
import com.mycompany.mang.dao.WhitelistDAO;
import com.mycompany.mang.model.Device;
import com.mycompany.mang.model.User;
import com.mycompany.mang.model.Whitelist;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/whitelist")
public class WhitelistServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        WhitelistDAO whitelistDAO = new WhitelistDAO();
        DeviceDAO deviceDAO = new DeviceDAO();

        String autoAdd = request.getParameter("auto_add");
        String mac = request.getParameter("mac");
        if ("true".equals(autoAdd) && mac != null && !mac.isEmpty()) {
            Device device = deviceDAO.getDeviceByMac(mac);
            String deviceName = resolveDeviceName(device, mac);
            whitelistDAO.addToWhitelist(mac, deviceName, user.getUsername());
            deviceDAO.updateWhitelistStatus(mac, true);

            String referer = request.getHeader("Referer");
            if (referer != null && !referer.contains("whitelist")) {
                response.sendRedirect(referer);
            } else {
                response.sendRedirect("devices");
            }
            return;
        }

        // Đồng bộ: nếu thiết bị đã được đánh dấu whitelist nhưng chưa có bản ghi trong bảng whitelist
        List<Device> allDevices = deviceDAO.getAllDevices();
        for (Device device : allDevices) {
            if (device.isWhitelisted() && !whitelistDAO.isWhitelisted(device.getMacAddress())) {
                String deviceName = resolveDeviceName(device, device.getMacAddress());
                whitelistDAO.addToWhitelist(device.getMacAddress(), deviceName, user.getUsername());
            }
        }

        List<Whitelist> whitelist = whitelistDAO.getAllWhitelist();
        if (mac != null) {
            request.setAttribute("prefillMac", mac);
        }
        request.setAttribute("whitelist", whitelist);
        request.getRequestDispatcher("whitelist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        String macAddress = request.getParameter("mac_address");
        WhitelistDAO whitelistDAO = new WhitelistDAO();
        DeviceDAO deviceDAO = new DeviceDAO();

        if ("add".equals(action)) {
            String deviceName = request.getParameter("device_name");
            whitelistDAO.addToWhitelist(macAddress, deviceName, user.getUsername());
            deviceDAO.updateWhitelistStatus(macAddress, true);
        } else if ("remove".equals(action)) {
            whitelistDAO.removeFromWhitelist(macAddress);
            deviceDAO.updateWhitelistStatus(macAddress, false);
        }

        response.sendRedirect("whitelist");
    }

    private String resolveDeviceName(Device device, String mac) {
        if (device != null) {
            if (device.getHostname() != null && !device.getHostname().isEmpty()) {
                return device.getHostname().replace(".lan", "");
            }
            if (device.getVendor() != null && !device.getVendor().isEmpty()) {
                return device.getVendor();
            }
        }
        return "Thiết bị " + mac.substring(Math.max(0, mac.length() - 5));
    }
}




