<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.mang.model.Event"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Intrusion Alert System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="includes/header.jsp"/>
    <div class="container mt-4">
        <h2>Dashboard</h2>
        <div class="row g-3">
            <div class="col-md-3">
                <div class="card text-white bg-primary">
                    <div class="card-body text-center">
                        <p class="h6">Tổng thiết bị</p>
                        <p class="display-6"><%= request.getAttribute("totalDevices") %></p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white bg-success">
                    <div class="card-body text-center">
                        <p class="h6">Đang online</p>
                        <p class="display-6"><%= request.getAttribute("onlineDevices") %></p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white bg-info">
                    <div class="card-body text-center">
                        <p class="h6">Đã whitelist</p>
                        <p class="display-6"><%= request.getAttribute("whitelistedDevices") %></p>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card text-white bg-danger">
                    <div class="card-body text-center">
                        <p class="h6">Không được phép</p>
                        <p class="display-6"><%= request.getAttribute("unauthorizedDevices") %></p>
                    </div>
                </div>
            </div>
        </div>

        <div class="mt-4">
            <h4>Sự kiện gần đây</h4>
            <table class="table table-striped">
                <thead>
                    <tr>
                        <th>Thời gian</th>
                        <th>Loại</th>
                        <th>Mô tả</th>
                        <th>Thiết bị</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        List<Event> events = (List<Event>) request.getAttribute("events");
                        if (events != null && !events.isEmpty()) {
                            for (Event event : events) {
                    %>
                    <tr>
                        <td><%= event.getTimestamp() %></td>
                        <td><%= event.getEventType() %></td>
                        <td><%= event.getDescription() %></td>
                        <td><%= event.getDeviceIp() %> (<%= event.getDeviceMac() %>)</td>
                    </tr>
                    <%      }
                        } else { %>
                    <tr>
                        <td colspan="4" class="text-center">Chưa có sự kiện nào</td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>




