<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Đăng ký</title></head>
<body>
<div class="row justify-content-center">
    <div class="col-md-8 col-lg-6">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-3 text-center">Đăng ký tài khoản</h1>
                <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.registerForm']}"/>
                <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
                <form:form modelAttribute="registerForm" action="${ctx}/register" method="post" novalidate="novalidate">
                    <div class="mb-3">
                        <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
                        <form:input path="username" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                        <form:errors path="username" cssClass="invalid-feedback"/>
                    </div>
                    <div class="mb-3">
                        <label for="fullName" class="form-label">Họ tên <span class="text-danger">*</span></label>
                        <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                        <form:errors path="fullName" cssClass="invalid-feedback"/>
                    </div>
                    <div class="row">
                        <div class="col-md-7 mb-3">
                            <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
                            <form:input path="email" type="email" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="email" cssClass="invalid-feedback"/>
                        </div>
                        <div class="col-md-5 mb-3">
                            <label for="phone" class="form-label">Số điện thoại</label>
                            <form:input path="phone" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="phone" cssClass="invalid-feedback"/>
                        </div>
                    </div>
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="password" class="form-label">Mật khẩu <span class="text-danger">*</span></label>
                            <form:password path="password" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="password" cssClass="invalid-feedback"/>
                        </div>
                        <div class="col-md-6 mb-3">
                            <label for="confirmPassword" class="form-label">Nhập lại mật khẩu <span class="text-danger">*</span></label>
                            <form:password path="confirmPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="confirmPassword" cssClass="invalid-feedback"/>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Đăng ký</button>
                </form:form>
                <p class="text-center mt-3 mb-0 small">Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></p>
            </div>
        </div>
    </div>
</div>
</body>
</html>
