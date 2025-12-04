<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.mang.model.Device"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Thiết bị không được phép</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="includes/header.jsp"/>
    <div class="container mt-4">
        <h2>⚠️ Thiết bị không được phép</h2>
        <table class="table table-striped">
            <thead>
                <tr>
                    <th>IP</th>
                    <th>MAC</th>
                    <th>Hostname</th>
                    <th>Vendor</th>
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
                    <td><%= d.getLastSeen() %></td>
                    <td>
                        <a href="whitelist?auto_add=true&mac=<%= d.getMacAddress() %>" class="btn btn-sm btn-primary">Thêm vào Whitelist</a>
                    </td>
                </tr>
                <%      }
                    } else { %>
                <tr>
                    <td colspan="6" class="text-center">Không có thiết bị nào không được phép</td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>




