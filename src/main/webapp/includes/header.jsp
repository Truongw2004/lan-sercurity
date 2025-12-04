<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.mycompany.mang.model.User"%>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login");
        return;
    }
%>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container-fluid">
        <a class="navbar-brand" href="dashboard">Intrusion Alert</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav me-auto">
                <li class="nav-item"><a class="nav-link" href="dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="devices">Thiết bị</a></li>
                <li class="nav-item"><a class="nav-link" href="unauthorized">Thiết bị không được phép</a></li>
                <li class="nav-item"><a class="nav-link" href="whitelist">Whitelist</a></li>
                <li class="nav-item"><a class="nav-link" href="events">Sự kiện</a></li>
            </ul>
            <span class="navbar-text me-3">Xin chào, <%= currentUser.getUsername() %></span>
            <a class="btn btn-outline-light btn-sm" href="logout">Đăng xuất</a>
        </div>
    </div>
</nav>




