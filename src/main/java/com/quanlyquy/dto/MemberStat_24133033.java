package com.quanlyquy.dto;

import com.quanlyquy.entity.User_24133033;

/** Thống kê hoàn thành nhiệm vụ của một thành viên trong khoảng thời gian lọc. */
public class MemberStat_24133033 {

    private final User_24133033 user;
    private long doneCount;
    private long paidAmount;
    private final long taskCount;

    public MemberStat_24133033(User_24133033 user, long taskCount) {
        this.user = user;
        this.taskCount = taskCount;
    }

    public void addDone(long amount) {
        this.doneCount++;
        this.paidAmount += amount;
    }

    public long getMissingCount() { return taskCount - doneCount; }

    public User_24133033 getUser() { return user; }
    public long getDoneCount() { return doneCount; }
    public long getPaidAmount() { return paidAmount; }
    public long getTaskCount() { return taskCount; }
}
