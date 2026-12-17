<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<%-- Câu 4: trang chi tiết một nhiệm vụ, có ảnh minh chứng lưu trong thư mục trên web --%>
<c:set var="isAdmin" value="${currentUser.admin}"/>
<c:set var="base" value="${isAdmin ? '/admin/projects' : '/user/projects'}"/>
<html>
<head><title>Chi tiết nhiệm vụ <c:out value="${project.code}"/></title></head>
<body>
<nav aria-label="breadcrumb"><ol class="breadcrumb">
    <li class="breadcrumb-item"><a href="${ctx}${base}">${isAdmin ? 'Quản lý nhiệm vụ' : 'Nhiệm vụ của tôi'}</a></li>
    <li class="breadcrumb-item active"><c:out value="${project.code}"/></li>
</ol></nav>
<%@ include file="/WEB-INF/views/common/messages.jspf" %>

<div class="row g-4">
    <div class="col-lg-6">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h1 class="h5 mb-0"><c:out value="${project.name}"/></h1>
                <span class="badge fs-6 bg-${project.status.color}">${project.status.label}</span>
            </div>
            <div class="card-body">
                <table class="table table-borderless mb-0">
                    <tr><th class="text-muted fw-normal" style="width:40%">Mã nhiệm vụ</th><td><strong><c:out value="${project.code}"/></strong></td></tr>
                    <tr><th class="text-muted fw-normal">Danh mục</th>
                        <td><c:out value="${project.category.name}"/>
                            <span class="badge ${project.category.type == 'THU' ? 'bg-success' : 'bg-danger'}">${project.category.type.label}</span></td></tr>
                    <tr><th class="text-muted fw-normal">Số tiền</th>
                        <td class="fs-5 fw-semibold"><fmt:formatNumber value="${project.amount}" maxFractionDigits="0"/> đ</td></tr>
                    <tr><th class="text-muted fw-normal">Ngày thực hiện</th><td>${project.taskDateText}</td></tr>
                    <tr><th class="text-muted fw-normal">Người khai báo</th>
                        <td><c:out value="${project.user.fullName}"/> (<c:out value="${project.user.username}"/>)</td></tr>
                    <tr><th class="text-muted fw-normal">Ngày khai báo</th><td>${project.createdAtText}</td></tr>
                    <c:if test="${project.status != 'PENDING'}">
                        <tr><th class="text-muted fw-normal">Người duyệt</th>
                            <td><c:out value="${project.reviewedBy.fullName}"/> lúc ${project.reviewedAtText}</td></tr>
                    </c:if>
                    <c:if test="${project.status == 'REJECTED'}">
                        <tr><th class="text-muted fw-normal">Lý do từ chối</th>
                            <td class="text-danger"><c:out value="${project.rejectReason}"/></td></tr>
                    </c:if>
                    <tr><th class="text-muted fw-normal">Mô tả</th>
                        <td style="white-space: pre-line"><c:out value="${project.description}"/></td></tr>
                </table>
            </div>
            <div class="card-footer bg-white d-flex flex-wrap gap-2">
                <c:if test="${isAdmin}">
                    <c:if test="${project.status != 'APPROVED'}">
                        <form method="post" action="${ctx}/admin/projects/${project.id}/approve">
                            <button type="submit" class="btn btn-success">Duyệt</button>
                        </form>
                    </c:if>
                    <c:if test="${project.status != 'REJECTED'}">
                        <button type="button" class="btn btn-danger" data-bs-toggle="modal" data-bs-target="#rejectModal"
                                data-action="${ctx}/admin/projects/${project.id}/reject"
                                data-name="${fn:escapeXml(project.code)}">Từ chối</button>
                    </c:if>
                </c:if>
                <c:if test="${isAdmin or project.editable}">
                    <a class="btn btn-outline-secondary" href="${ctx}${base}/${project.id}/edit">Sửa</a>
                    <form method="post" action="${ctx}${base}/${project.id}/delete"
                          onsubmit="return confirm('Xóa nhiệm vụ này? Ảnh minh chứng cũng bị xóa.');">
                        <button type="submit" class="btn btn-outline-danger">Xóa</button>
                    </form>
                </c:if>
                <a class="btn btn-link ms-auto" href="${ctx}${base}">&laquo; Quay lại danh sách</a>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white"><strong>Hình minh chứng</strong></div>
            <div class="card-body text-center">
                <c:choose>
                    <c:when test="${not empty project.evidenceImage}">
                        <a href="${ctx}${project.evidenceImage}" target="_blank" rel="noopener">
                            <img class="evidence-image" src="${ctx}${project.evidenceImage}"
                                 alt="Minh chứng: ${fn:escapeXml(project.name)}">
                        </a>
                        <div class="small text-muted mt-2">Đường dẫn trên web: <code>${project.evidenceImage}</code></div>
                    </c:when>
                    <c:otherwise><p class="text-muted my-5">Chưa có ảnh minh chứng.</p></c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>
<c:if test="${isAdmin}"><%@ include file="/WEB-INF/views/common/reject-modal.jspf" %></c:if>
</body>
</html>
