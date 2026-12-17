<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%-- SiteMesh Decorator cho vai trò User (và khách chưa đăng nhập) --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><sitemesh:write property="title"/> | Quản lý quỹ lớp</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="${ctx}/css/app.css">
    <sitemesh:write property="head"/>
</head>
<body class="d-flex flex-column min-vh-100 bg-light">
<header>
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
        <div class="container">
            <a class="navbar-brand fw-bold" href="${ctx}/">Quỹ lớp</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainMenu"
                    aria-controls="mainMenu" aria-expanded="false" aria-label="Menu">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="mainMenu">
                <ul class="navbar-nav me-auto">
                    <li class="nav-item">
                        <c:choose>
                            <c:when test="${empty currentUser}"><a class="nav-link" href="${ctx}/">Trang Chủ</a></c:when>
                            <c:when test="${currentUser.admin}"><a class="nav-link" href="${ctx}/admin/dashboard">Trang Chủ</a></c:when>
                            <c:otherwise><a class="nav-link" href="${ctx}/user/dashboard">Trang Chủ</a></c:otherwise>
                        </c:choose>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${ctx}${currentUser.admin ? '/admin/projects' : '/user/projects'}">Sản phẩm</a>
                    </li>
                </ul>
                <ul class="navbar-nav">
                    <c:choose>
                        <c:when test="${empty currentUser}">
                            <li class="nav-item"><a class="nav-link" href="${ctx}/login">Đăng nhập</a></li>
                            <li class="nav-item"><a class="nav-link" href="${ctx}/register">Đăng ký</a></li>
                        </c:when>
                        <c:otherwise>
                            <li class="nav-item">
                                <a class="nav-link" href="${ctx}${currentUser.admin ? '/admin/profile' : '/user/profile'}">
                                    Profile (<c:out value="${currentUser.fullName}"/>)
                                </a>
                            </li>
                            <li class="nav-item"><a class="nav-link" href="${ctx}/logout">Đăng xuất</a></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>
        </div>
    </nav>
</header>

<main class="flex-grow-1 py-4">
    <div class="container">
        <sitemesh:write property="body"/>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
