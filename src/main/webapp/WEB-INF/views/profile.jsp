<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Profile</title></head>
<body>
<h1 class="h3 mb-3">Thông tin cá nhân</h1>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<div class="row g-4">
    <div class="col-lg-4">
        <div class="card shadow-sm">
            <div class="card-body">
                <h2 class="h5"><c:out value="${profileUser.fullName}"/></h2>
                <p class="mb-1">Tên đăng nhập: <strong><c:out value="${profileUser.username}"/></strong></p>
                <p class="mb-1">Vai trò:
                    <span class="badge ${profileUser.admin ? 'bg-danger' : 'bg-primary'}">${profileUser.role}</span>
                </p>
                <p class="mb-0">Email: <c:out value="${profileUser.email}"/></p>
            </div>
        </div>
    </div>
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="card-body">
                <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.profileForm']}"/>
                <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
                <form:form modelAttribute="profileForm" action="${ctx}${profileUrl}" method="post" novalidate="novalidate">
                    <div class="mb-3">
                        <label for="fullName" class="form-label">Họ tên</label>
                        <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                        <form:errors path="fullName" cssClass="invalid-feedback"/>
                    </div>
                    <div class="row">
                        <div class="col-md-7 mb-3">
                            <label for="email" class="form-label">Email</label>
                            <form:input path="email" type="email" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="email" cssClass="invalid-feedback"/>
                        </div>
                        <div class="col-md-5 mb-3">
                            <label for="phone" class="form-label">Số điện thoại</label>
                            <form:input path="phone" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="phone" cssClass="invalid-feedback"/>
                        </div>
                    </div>
                    <hr>
                    <p class="text-muted small">Đổi mật khẩu (để trống nếu không đổi)</p>
                    <div class="row">
                        <div class="col-md-4 mb-3">
                            <label for="currentPassword" class="form-label">Mật khẩu hiện tại</label>
                            <form:password path="currentPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="currentPassword" cssClass="invalid-feedback"/>
                        </div>
                        <div class="col-md-4 mb-3">
                            <label for="newPassword" class="form-label">Mật khẩu mới</label>
                            <form:password path="newPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="newPassword" cssClass="invalid-feedback"/>
                        </div>
                        <div class="col-md-4 mb-3">
                            <label for="confirmPassword" class="form-label">Nhập lại mật khẩu mới</label>
                            <form:password path="confirmPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="confirmPassword" cssClass="invalid-feedback"/>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                </form:form>
            </div>
        </div>
    </div>
</div>
</body>
</html>
