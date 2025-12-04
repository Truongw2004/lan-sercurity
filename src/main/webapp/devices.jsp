<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.mang.model.Device"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Danh sách thiết bị</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="includes/header.jsp"/>
    <div class="container mt-4">
        <h2>Danh sách thiết bị</h2>
        <table class="table table-striped">
            <thead>
                <tr>
                    <th>IP</th>
                    <th>MAC</th>
                    <th>Hostname</th>
                    <th>Vendor</th>
                    <th>Trạng thái</th>
                    <th>Whitelist</th>
                    <th>Lần cuối</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <%
                    List<Device> devices = (List<Device>) request.getAttribute("devices");
                    if (devices != null && !devices.isEmpty()) {
                        for (Device d : devices) {
                %>
                <tr>
                    <td><%= d.getIpAddress() %></td>
                    <td><%= d.getMacAddress() %></td>
                    <td><%= d.getHostname() != null ? d.getHostname() : "N/A" %></td>
                    <td><%= d.getVendor() != null ? d.getVendor() : "N/A" %></td>
                    <td><span class="badge <%= d.isOnline() ? "bg-success" : "bg-secondary" %>"><%= d.isOnline() ? "Online" : "Offline" %></span></td>
                    <td><span class="badge <%= d.isWhitelisted() ? "bg-info" : "bg-warning" %>"><%= d.isWhitelisted() ? "Có" : "Không" %></span></td>
                    <td><%= d.getLastSeen() %></td>
                    <td>
                        <% if (!d.isWhitelisted()) { %>
                            <a href="whitelist?auto_add=true&mac=<%= d.getMacAddress() %>" class="btn btn-sm btn-primary">Thêm vào Whitelist</a>
                        <% } %>
                    </td>
                </tr>
                <%      }
                    } else { %>
                <tr>
                    <td colspan="8" class="text-center">Chưa có thiết bị nào</td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>




