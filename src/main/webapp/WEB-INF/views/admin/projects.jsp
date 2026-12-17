<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<html>
<head><title>Quản lý nhiệm vụ</title></head>
<body>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h1 class="h3 mb-0">Sản phẩm: duyệt và quản lý nhiệm vụ (Project)</h1>
    <a class="btn btn-primary" href="${ctx}/admin/projects/new">+ Thêm nhiệm vụ</a>
</div>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>
<c:set var="baseUrl" value="/admin/projects"/>
<%@ include file="/WEB-INF/views/common/search-form.jspf" %>
<%-- URL hiện tại (giữ bộ lọc và trang) để quay lại sau khi duyệt / từ chối --%>
<c:url var="backUrl" value="/admin/projects">
    <c:param name="keyword" value="${keyword}"/><c:param name="status" value="${status}"/>
    <c:param name="page" value="${pageData.number + 1}"/>
</c:url>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light"><tr>
                <th>Mã</th><th>Ảnh</th><th>Nhiệm vụ</th><th>Thành viên</th><th>Danh mục</th><th>Ngày</th>
                <th class="text-end">Số tiền</th><th>Trạng thái</th><th class="text-end">Thao tác</th>
            </tr></thead>
            <tbody>
            <c:if test="${empty pageData.content}">
                <tr><td colspan="9" class="text-center text-muted py-4">Không tìm thấy nhiệm vụ nào.</td></tr>
            </c:if>
            <c:forEach items="${pageData.content}" var="p">
                <tr>
                    <td><c:out value="${p.code}"/></td>
                    <td><c:if test="${not empty p.evidenceImage}">
                        <a href="${ctx}${p.evidenceImage}" target="_blank" rel="noopener"><img class="evidence-thumb" src="${ctx}${p.evidenceImage}" alt="Minh chứng"></a>
                    </c:if></td>
                    <td><a href="${ctx}/admin/projects/${p.id}"><c:out value="${p.name}"/></a>
                        <c:if test="${p.status == 'REJECTED'}">
                            <div class="small text-danger">Lý do: <c:out value="${p.rejectReason}"/></div>
                        </c:if>
                    </td>
                    <td><c:out value="${p.user.fullName}"/></td>
                    <td><c:out value="${p.category.name}"/></td>
                    <td>${p.taskDateText}</td>
                    <td class="text-end"><fmt:formatNumber value="${p.amount}" maxFractionDigits="0"/> đ</td>
                    <td><span class="badge bg-${p.status.color}">${p.status.label}</span></td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-primary" href="${ctx}/admin/projects/${p.id}">Xem</a>
                        <c:if test="${p.status != 'APPROVED'}">
                            <form class="d-inline" method="post" action="${ctx}/admin/projects/${p.id}/approve">
                                <input type="hidden" name="back" value="${fn:escapeXml(backUrl)}">
                                <button type="submit" class="btn btn-sm btn-success">Duyệt</button>
                            </form>
                        </c:if>
                        <c:if test="${p.status != 'REJECTED'}">
                            <button type="button" class="btn btn-sm btn-danger" data-bs-toggle="modal" data-bs-target="#rejectModal"
                                    data-action="${ctx}/admin/projects/${p.id}/reject"
                                    data-name="${fn:escapeXml(p.code)}" data-back="${fn:escapeXml(backUrl)}">Từ chối</button>
                        </c:if>
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/projects/${p.id}/edit">Sửa</a>
                        <form class="d-inline" method="post" action="${ctx}/admin/projects/${p.id}/delete"
                              onsubmit="return confirm('Xóa nhiệm vụ ${fn:escapeXml(p.code)}?');">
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
