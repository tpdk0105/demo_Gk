<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title><c:out value="${errorTitle}"/></title></head>
<body>
<div class="text-center py-5">
    <h1 class="h3"><c:out value="${errorTitle}"/></h1>
    <p class="text-muted"><c:out value="${errorMessage}"/></p>
    <a class="btn btn-primary" href="${ctx}/">Về trang chủ</a>
    <a class="btn btn-outline-secondary" href="javascript:history.back()">Quay lại</a>
</div>
</body>
</html>
