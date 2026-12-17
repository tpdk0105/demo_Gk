<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>${empty project ? 'Thêm nhiệm vụ' : 'Sửa nhiệm vụ'}</title></head>
<body>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="${ctx}/admin/projects">Quản lý nhiệm vụ</a></li>
    <li class="breadcrumb-item active">${empty project ? 'Thêm nhiệm vụ' : 'Sửa nhiệm vụ'}</li>
</ol></nav>
<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4 mb-3">
            <c:choose>
                <c:when test="${empty project}">Thêm nhiệm vụ</c:when>
                <c:otherwise>Sửa nhiệm vụ <c:out value="${project.code}"/>
                    <span class="badge bg-${project.status.color} align-middle">${project.status.label}</span></c:otherwise>
            </c:choose>
        </h1>
        <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.projectForm']}"/>
        <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
        <form:form modelAttribute="projectForm" action="${ctx}/admin/projects/save" method="post"
                   enctype="multipart/form-data" novalidate="novalidate">
            <div class="mb-3">
                <label for="userId" class="form-label">Thành viên khai báo <span class="text-danger">*</span></label>
                <form:select path="userId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                    <form:option value="" label="-- Chọn thành viên --"/>
                    <c:if test="${not empty project and project.user.admin}">
                        <form:option value="${project.user.id}" label="${project.user.fullName} (${project.user.username})"/>
                    </c:if>
                    <c:forEach items="${members}" var="m">
                        <form:option value="${m.id}" label="${m.fullName} (${m.username})"/>
                    </c:forEach>
                </form:select>
                <form:errors path="userId" cssClass="invalid-feedback"/>
            </div>
            <%@ include file="/WEB-INF/views/common/project-form-fields.jspf" %>
            <button type="submit" class="btn btn-primary">Lưu</button>
            <a class="btn btn-outline-secondary" href="${ctx}/admin/projects">Hủy</a>
        </form:form>
    </div>
</div>
</body>
</html>
