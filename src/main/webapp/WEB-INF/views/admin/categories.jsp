<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Quản lý danh mục</title></head>
<body>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h1 class="h3 mb-0">Quản lý danh mục (Category)</h1>
    <a class="btn btn-primary" href="${ctx}/admin/categories/new">+ Thêm danh mục</a>
</div>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<c:set var="baseUrl" value="/admin/categories"/>
<%@ include file="/WEB-INF/views/common/search-form.jspf" %>
<c:url var="backUrl" value="/admin/categories">
    <c:param name="keyword" value="${keyword}"/><c:param name="status" value="${status}"/>
    <c:param name="page" value="${pageData.number + 1}"/>
</c:url>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light"><tr>
                <th>Mã</th><th>Tên danh mục</th><th>Loại</th><th>Mô tả</th><th>Người tạo / đề xuất</th>
                <th>Trạng thái</th><th class="text-end">Thao tác</th>
            </tr></thead>
            <tbody>
            <c:if test="${empty pageData.content}">
                <tr><td colspan="7" class="text-center text-muted py-4">Không tìm thấy danh mục nào.</td></tr>
            </c:if>
            <c:forEach items="${pageData.content}" var="cat">
                <tr>
                    <td><strong><c:out value="${cat.code}"/></strong></td>
                    <td><c:out value="${cat.name}"/></td>
                    <td><span class="badge ${cat.type == 'THU' ? 'bg-success' : 'bg-danger'}">${cat.type.label}</span></td>
                    <td class="small"><c:out value="${cat.description}"/></td>
                    <td><c:out value="${cat.createdBy.fullName}"/></td>
                    <td><span class="badge bg-${cat.status.color}">${cat.status.label}</span>
                        <c:if test="${cat.status == 'REJECTED'}">
                            <div class="small text-danger">Lý do: <c:out value="${cat.rejectReason}"/></div>
                        </c:if>
                    </td>
                    <td class="text-end text-nowrap">
                        <c:if test="${cat.status != 'APPROVED'}">
                            <form class="d-inline" method="post" action="${ctx}/admin/categories/${cat.id}/approve">
                                <input type="hidden" name="back" value="${fn:escapeXml(backUrl)}">
                                <button type="submit" class="btn btn-sm btn-success">Duyệt</button>
                            </form>
                        </c:if>
                        <c:if test="${cat.status != 'REJECTED'}">
                            <button type="button" class="btn btn-sm btn-danger" data-bs-toggle="modal" data-bs-target="#rejectModal"
                                    data-action="${ctx}/admin/categories/${cat.id}/reject"
                                    data-name="${fn:escapeXml(cat.name)}" data-back="${fn:escapeXml(backUrl)}">Từ chối</button>
                        </c:if>
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/categories/${cat.id}/edit">Sửa</a>
                        <form class="d-inline" method="post" action="${ctx}/admin/categories/${cat.id}/delete"
                              onsubmit="return confirm('Xóa danh mục ${fn:escapeXml(cat.code)}?');">
                            <input type="hidden" name="back" value="${fn:escapeXml(backUrl)}">
                            <button type="submit" class="btn btn-sm btn-outline-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/pagination.jspf" %>
<%@ include file="/WEB-INF/views/common/reject-modal.jspf" %>
</body>
</html>
