package com.mycompany.mang.servlet;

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

@WebServlet("/events")
public class EventsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        EventDAO eventDAO = new EventDAO();
        List<Event> events = eventDAO.getRecentEvents(50);
        request.setAttribute("events", events);
        request.getRequestDispatcher("events.jsp").forward(request, response);
    }
}




