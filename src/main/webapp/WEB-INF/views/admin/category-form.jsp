<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>${empty categoryForm.id ? 'Thêm danh mục' : 'Sửa danh mục'}</title></head>
<body>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="${ctx}/admin/categories">Quản lý danh mục</a></li>
    <li class="breadcrumb-item active">${empty categoryForm.id ? 'Thêm danh mục' : 'Sửa danh mục'}</li>
</ol></nav>
<div class="row"><div class="col-lg-7">
<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4 mb-3">${empty categoryForm.id ? 'Thêm danh mục' : 'Sửa danh mục'}</h1>
        <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.categoryForm']}"/>
        <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
        <form:form modelAttribute="categoryForm" action="${ctx}/admin/categories/save" method="post" novalidate="novalidate">
            <%@ include file="/WEB-INF/views/common/category-form-fields.jspf" %>
            <button type="submit" class="btn btn-primary">Lưu</button>
            <a class="btn btn-outline-secondary" href="${ctx}/admin/categories">Hủy</a>
        </form:form>
    </div>
</div>
</div></div>
</body>
</html>
