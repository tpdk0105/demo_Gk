package com.quanlyquy.dto;

import com.quanlyquy.entity.User_24133033;

/** Thống kê nhiệm vụ của một thành viên trong khoảng lọc. */
public class MemberStat_24133033 {

    private final User_24133033 user;
    private long declaredCount;
    private long approvedCount;
    private long pendingCount;
    private long rejectedCount;
    /** Tổng tiền đã đóng vào quỹ (nhiệm vụ THU đã duyệt). */
    private long paidAmount;

    public MemberStat_24133033(User_24133033 user) {
        this.user = user;
    }

    public void addDeclared() { declaredCount++; }
    public void addApproved(long paid) { approvedCount++; paidAmount += paid; }
    public void addPending() { pendingCount++; }
    public void addRejected() { rejectedCount++; }

    public User_24133033 getUser() { return user; }
    public long getDeclaredCount() { return declaredCount; }
    public long getApprovedCount() { return approvedCount; }
    public long getPendingCount() { return pendingCount; }
    public long getRejectedCount() { return rejectedCount; }
    public long getPaidAmount() { return paidAmount; }
}
