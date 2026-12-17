<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Nhiệm vụ của tôi</title></head>
<body>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h1 class="h3 mb-0">Sản phẩm: nhiệm vụ của tôi</h1>
    <div class="d-flex gap-2">
        <a class="btn btn-outline-primary" href="${ctx}/user/categories/propose">Đề xuất danh mục</a>
        <a class="btn btn-primary" href="${ctx}/user/projects/new">+ Khai báo nhiệm vụ</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<c:set var="baseUrl" value="/user/projects"/>
<%@ include file="/WEB-INF/views/common/search-form.jspf" %>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light"><tr>
                <th>Mã</th><th>Ảnh</th><th>Nhiệm vụ</th><th>Danh mục</th><th>Ngày</th>
                <th class="text-end">Số tiền</th><th>Trạng thái</th><th></th>
            </tr></thead>
            <tbody>
            <c:if test="${empty pageData.content}">
                <tr><td colspan="8" class="text-center text-muted py-4">Không có nhiệm vụ nào.</td></tr>
            </c:if>
            <c:forEach items="${pageData.content}" var="p">
                <tr>
                    <td><c:out value="${p.code}"/></td>
                    <td><c:if test="${not empty p.evidenceImage}"><img class="evidence-thumb" src="${ctx}${p.evidenceImage}" alt="Minh chứng"></c:if></td>
                    <td><a href="${ctx}/user/projects/${p.id}"><c:out value="${p.name}"/></a>
                        <c:if test="${p.status == 'REJECTED'}">
                            <div class="small text-danger">Lý do: <c:out value="${p.rejectReason}"/></div>
                        </c:if>
                    </td>
                    <td><c:out value="${p.category.name}"/></td>
                    <td>${p.taskDateText}</td>
                    <td class="text-end"><fmt:formatNumber value="${p.amount}" maxFractionDigits="0"/> đ</td>
                    <td><span class="badge bg-${p.status.color}">${p.status.label}</span></td>
                    <td class="text-nowrap">
                        <a class="btn btn-sm btn-outline-primary" href="${ctx}/user/projects/${p.id}">Xem</a>
                        <c:if test="${p.editable}">
                            <a class="btn btn-sm btn-outline-secondary" href="${ctx}/user/projects/${p.id}/edit">Sửa</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/pagination.jspf" %>
</body>
</html>
