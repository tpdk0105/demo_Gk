<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Đề xuất danh mục</title></head>
<body>
<h1 class="h3 mb-3">Đề xuất danh mục mới</h1>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<div class="row g-4">
    <div class="col-lg-5">
        <div class="card shadow-sm">
            <div class="card-body">
                <p class="text-muted small">Danh mục đề xuất cần Admin duyệt trước khi dùng để khai báo nhiệm vụ.</p>
                <c:set var="br" value="${requestScope['org.springframework.validation.BindingResult.categoryForm']}"/>
                <%@ include file="/WEB-INF/views/common/global-errors.jspf" %>
                <form:form modelAttribute="categoryForm" action="${ctx}/user/categories/propose" method="post" novalidate="novalidate">
                    <%@ include file="/WEB-INF/views/common/category-form-fields.jspf" %>
                    <button type="submit" class="btn btn-primary">Gửi đề xuất</button>
                </form:form>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="card shadow-sm">
            <div class="card-header bg-white"><strong>Danh mục tôi đã đề xuất</strong></div>
            <div class="table-responsive">
                <table class="table table-hover mb-0">
                    <thead class="table-light"><tr><th>Mã</th><th>Tên</th><th>Loại</th><th>Trạng thái</th></tr></thead>
                    <tbody>
                    <c:if test="${empty myCategories}">
                        <tr><td colspan="4" class="text-center text-muted py-3">Bạn chưa đề xuất danh mục nào.</td></tr>
                    </c:if>
                    <c:forEach items="${myCategories}" var="cat">
                        <tr>
                            <td><c:out value="${cat.code}"/></td>
                            <td><c:out value="${cat.name}"/></td>
                            <td>${cat.type.label}</td>
                            <td><span class="badge bg-${cat.status.color}">${cat.status.label}</span>
                                <c:if test="${cat.status == 'REJECTED'}">
                                    <div class="small text-danger">Lý do: <c:out value="${cat.rejectReason}"/></div>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
</body>
</html>
