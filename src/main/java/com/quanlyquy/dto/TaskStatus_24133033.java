package com.quanlyquy.dto;

import com.quanlyquy.entity.Task_24133033;

import java.time.LocalDate;

/** Một dòng trong bảng nhiệm vụ: trạng thái của người đang đăng nhập và tiến độ của cả lớp. */
public class TaskStatus_24133033 {

    private final Task_24133033 task;
    private final boolean done;
    private final LocalDate doneDate;
    private final boolean overdue;
    private final long doneCount;
    private final long memberCount;

    public TaskStatus_24133033(Task_24133033 task, boolean done, LocalDate doneDate,
                               boolean overdue, long doneCount, long memberCount) {
        this.task = task;
        this.done = done;
        this.doneDate = doneDate;
        this.overdue = overdue;
        this.doneCount = doneCount;
        this.memberCount = memberCount;
    }

    /** Phần trăm thành viên đã hoàn thành nhiệm vụ. */
    public int getDonePercent() {
        return memberCount == 0 ? 0 : (int) Math.round(doneCount * 100.0 / memberCount);
    }

    public Task_24133033 getTask() { return task; }
    public boolean isDone() { return done; }
    public LocalDate getDoneDate() { return doneDate; }
    public boolean isOverdue() { return overdue; }
    public long getDoneCount() { return doneCount; }
    public long getMemberCount() { return memberCount; }
}
