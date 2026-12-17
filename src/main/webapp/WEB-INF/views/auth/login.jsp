<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Đăng nhập</title></head>
<body>
<div class="row justify-content-center">
    <div class="col-md-6 col-lg-5">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 mb-3 text-center">Đăng nhập</h1>
                <%@ include file="/WEB-INF/views/common/messages.jspf" %>
                <form action="${ctx}/login" method="post" novalidate>
                    <div class="mb-3">
                        <label for="username" class="form-label">Tên đăng nhập</label>
                        <input type="text" class="form-control" id="username" name="username" required autofocus
                               value="${fn:escapeXml(username)}">
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Mật khẩu</label>
                        <input type="password" class="form-control" id="password" name="password" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Đăng nhập</button>
                </form>
                <p class="text-center mt-3 mb-0 small">
                    Chưa có tài khoản? <a href="${ctx}/register">Đăng ký</a>
                </p>
            </div>
        </div>
        <p class="text-muted small text-center mt-3">
            Tài khoản mẫu: <code>admin</code> / <code>user01</code> … <code>user06</code>, mật khẩu <code>123456</code>
        </p>
    </div>
</div>
</body>
</html>
