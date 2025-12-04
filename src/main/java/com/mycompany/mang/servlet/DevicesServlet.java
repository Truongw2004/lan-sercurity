package com.mycompany.mang.servlet;

import com.mycompany.mang.dao.DeviceDAO;
import com.mycompany.mang.model.Device;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/devices")
public class DevicesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        DeviceDAO deviceDAO = new DeviceDAO();
        List<Device> allDevices = deviceDAO.getAllDevices();
        List<Device> onlineDevices = new ArrayList<>();
        for (Device device : allDevices) {
            if (device.isOnline()) {
                onlineDevices.add(device);
            }
        }

        request.setAttribute("devices", onlineDevices);
        request.getRequestDispatcher("devices.jsp").forward(request, response);
    }
}




