<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.mang.model.Whitelist"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Whitelist</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="includes/header.jsp"/>
    <div class="container mt-4">
        <h2>Whitelist</h2>
        <div class="card mb-4">
            <div class="card-body">
                <h5>Thêm thiết bị vào Whitelist</h5>
                <form method="POST" action="whitelist">
                    <input type="hidden" name="action" value="add">
                    <div class="row g-3">
                        <div class="col-md-4">
                            <input type="text" class="form-control" name="mac_address"
                                   placeholder="MAC Address" value="${prefillMac}" required>
                        </div>
                        <div class="col-md-4">
                            <input type="text" class="form-control" name="device_name"
                                   placeholder="Tên thiết bị" required>
                        </div>
                        <div class="col-md-4">
                            <button type="submit" class="btn btn-primary">Thêm</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
        <table class="table table-striped">
            <thead>
                <tr>
                    <th>MAC Address</th>
                    <th>Tên thiết bị</th>
                    <th>Thêm bởi</th>
                    <th>Ngày thêm</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <%
                    List<Whitelist> whitelist = (List<Whitelist>) request.getAttribute("whitelist");
                    if (whitelist == null) {
                        whitelist = new java.util.ArrayList<>();
                    }
                    if (!whitelist.isEmpty()) {
                        for (Whitelist w : whitelist) {
                %>
                <tr>
                    <td><%= w.getMacAddress() != null ? w.getMacAddress() : "N/A" %></td>
                    <td><%= w.getDeviceName() != null ? w.getDeviceName() : "N/A" %></td>
                    <td><%= w.getAddedBy() != null ? w.getAddedBy() : "N/A" %></td>
                    <td><%= w.getAddedAt() != null ? w.getAddedAt() : "N/A" %></td>
                    <td>
                        <form method="POST" action="whitelist" style="display:inline;">
                            <input type="hidden" name="action" value="remove">
                            <input type="hidden" name="mac_address" value="<%= w.getMacAddress() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
                <%      }
                    } else { %>
                <tr>
                    <td colspan="5" class="text-center">Chưa có thiết bị nào trong whitelist</td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>




