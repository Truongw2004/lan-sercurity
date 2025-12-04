package com.mycompany.mang.servlet;

import com.mycompany.mang.dao.DeviceDAO;
import com.mycompany.mang.dao.EventDAO;
import com.mycompany.mang.model.Event;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        DeviceDAO deviceDAO = new DeviceDAO();
        EventDAO eventDAO = new EventDAO();

        request.setAttribute("totalDevices", deviceDAO.getTotalDeviceCount());
        request.setAttribute("onlineDevices", deviceDAO.getOnlineDeviceCount());
        request.setAttribute("whitelistedDevices", deviceDAO.getWhitelistedDeviceCount());
        request.setAttribute("unauthorizedDevices", deviceDAO.getUnauthorizedDeviceCount());

        List<Event> events = eventDAO.getRecentEvents(10);
        request.setAttribute("events", events);

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}




