<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>${empty project ? 'Khai báo nhiệm vụ' : 'Sửa nhiệm vụ'}</title></head>
<body>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="${ctx}/user/projects">Nhiệm vụ của tôi</a></li>
    <li class="breadcrumb-item active">${empty project ? 'Khai báo nhiệm vụ' : 'Sửa nhiệm vụ'}</li>
</ol></nav>
<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4 mb-3">
            <c:choose>
                <c:when test="${empty project}">Khai báo nhiệm vụ</c:when>
                <c:otherwise>Sửa nhiệm vụ <c:out value="${project.code}"/></c:otherwise>
            </c:choose>
        </h1>
        <c:if test="${not empty project and project.status == 'REJECTED'}">
            <div class="alert alert-warning">Nhiệm vụ đã bị từ chối với lý do: <strong><c:out value="${project.rejectReason}"/></strong>.
                Sau khi sửa, nhiệm vụ sẽ được gửi lại để Admin duyệt.</div>
        </c:if>
        <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.projectForm']}"/>
        <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
        <form:form modelAttribute="projectForm" action="${ctx}/user/projects/save" method="post"
                   enctype="multipart/form-data" novalidate="novalidate">
            <%@ include file="/WEB-INF/views/common/project-form-fields.jspf" %>
            <button type="submit" class="btn btn-primary">${empty project ? 'Gửi khai báo' : 'Lưu và gửi duyệt lại'}</button>
            <a class="btn btn-outline-secondary" href="${ctx}/user/projects">Hủy</a>
        </form:form>
    </div>
</div>
</body>
</html>
