<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Trang Chủ</title></head>
<body>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<div class="p-4 p-md-5 mb-4 bg-white rounded-3 shadow-sm">
    <h1 class="display-6 fw-bold">Website quản lý quỹ lớp / quỹ câu lạc bộ</h1>
    <p class="lead mb-4">
        Thành viên khai báo nhiệm vụ (đóng quỹ, đóng góp, khoản chi) kèm ảnh minh chứng như biên lai chuyển tiền.
        Thủ quỹ (Admin) duyệt hoặc từ chối có lý do. Mọi khoản thu chi đã duyệt được thống kê công khai.
    </p>
    <c:choose>
        <c:when test="${empty currentUser}">
            <a class="btn btn-primary btn-lg me-2" href="${ctx}/login">Đăng nhập</a>
            <a class="btn btn-outline-primary btn-lg" href="${ctx}/register">Đăng ký</a>
        </c:when>
        <c:otherwise>
            <a class="btn btn-primary btn-lg" href="${ctx}${currentUser.admin ? '/admin/dashboard' : '/user/dashboard'}">Vào Dashboard</a>
        </c:otherwise>
    </c:choose>
</div>

<div class="row g-3 mb-4">
    <div class="col-md-6">
        <div class="card stat-card border-primary h-100">
            <div class="card-body">
                <div class="stat-label">Số dư quỹ hiện tại</div>
                <div class="stat-value text-primary"><fmt:formatNumber value="${fundBalance}" maxFractionDigits="0"/> đ</div>
            </div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="card stat-card h-100">
            <div class="card-body">
                <div class="stat-label">Số thành viên</div>
                <div class="stat-value">${memberCount}</div>
            </div>
        </div>
    </div>
</div>

<div class="card shadow-sm">
    <div class="card-header bg-white"><strong>Danh mục nhiệm vụ</strong></div>
    <ul class="list-group list-group-flush">
        <c:forEach items="${categories}" var="c">
            <li class="list-group-item d-flex justify-content-between align-items-center">
                <span><span class="badge bg-secondary me-2"><c:out value="${c.code}"/></span><c:out value="${c.name}"/></span>
                <span class="badge ${c.type == 'THU' ? 'bg-success' : 'bg-danger'}">${c.type.label}</span>
            </li>
        </c:forEach>
    </ul>
</div>
</body>
</html>
