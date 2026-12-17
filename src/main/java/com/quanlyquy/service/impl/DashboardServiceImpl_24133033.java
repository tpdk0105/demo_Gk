package com.quanlyquy.service.impl;

import com.quanlyquy.dto.DashboardData_24133033;
import com.quanlyquy.dto.MemberStat_24133033;
import com.quanlyquy.dto.MonthlyStat_24133033;
import com.quanlyquy.dto.TaskStatus_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.Task_24133033;
import com.quanlyquy.entity.TransactionType_24133033;
import com.quanlyquy.entity.Transaction_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.repository.TaskRepository_24133033;
import com.quanlyquy.repository.TransactionRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl_24133033 implements DashboardService_24133033 {

    private final UserRepository_24133033 userRepository;
    private final TaskRepository_24133033 taskRepository;
    private final TransactionRepository_24133033 transactionRepository;

    public DashboardServiceImpl_24133033(UserRepository_24133033 userRepository,
                                         TaskRepository_24133033 taskRepository,
                                         TransactionRepository_24133033 transactionRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public DashboardData_24133033 getDashboard(Long userId, LocalDate from, LocalDate to) {
        User_24133033 user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng id = " + userId));
        LocalDate today = LocalDate.now();

        DashboardData_24133033 data = new DashboardData_24133033();
        data.setUser(user);
        data.setFrom(from);
        data.setTo(to);

        // 1. Thống kê quỹ trong khoảng lọc
        data.setTotalIncome(transactionRepository.sumAmountByTypeBetween(TransactionType_24133033.THU, from, to));
        data.setTotalExpense(transactionRepository.sumAmountByTypeBetween(TransactionType_24133033.CHI, from, to));
        List<Transaction_24133033> transactions = transactionRepository.findAllBetween(from, to);
        data.setTransactions(transactions);
        data.setTransactionCount(transactions.size());

        // 2. Thống kê quỹ từ trước đến nay
        data.setFundBalance(transactionRepository.sumAmountByType(TransactionType_24133033.THU)
                - transactionRepository.sumAmountByType(TransactionType_24133033.CHI));
        List<User_24133033> members = userRepository.findByRoleOrderByFullNameAsc(Role_24133033.USER);
        data.setMemberCount(members.size());

        // 3. Nhiệm vụ có hạn trong khoảng lọc và ai đã hoàn thành
        List<Task_24133033> tasks = taskRepository.findByDueDateBetweenOrderByDueDateAsc(from, to);
        List<Transaction_24133033> taskPayments = tasks.isEmpty()
                ? Collections.emptyList()
                : transactionRepository.findByTypeAndTaskIn(TransactionType_24133033.THU, tasks);

        // taskId -> (userId -> ngày hoàn thành sớm nhất)
        Map<Long, Map<Long, LocalDate>> doneByTask = new HashMap<>();
        for (Transaction_24133033 p : taskPayments) {
            doneByTask.computeIfAbsent(p.getTask().getId(), k -> new HashMap<>())
                    .merge(p.getUser().getId(), p.getTransactionDate(),
                            (a, b) -> a.isBefore(b) ? a : b);
        }

        // 3a. Trạng thái từng nhiệm vụ đối với người đang đăng nhập
        List<TaskStatus_24133033> taskStatuses = new ArrayList<>();
        long myDone = 0;
        long myOverdueCount = 0;
        long myOverdueAmount = 0;
        for (Task_24133033 task : tasks) {
            Map<Long, LocalDate> doneUsers = doneByTask.getOrDefault(task.getId(), Collections.emptyMap());
            LocalDate myDoneDate = doneUsers.get(user.getId());
            boolean done = myDoneDate != null;
            boolean overdue = !done && task.getDueDate().isBefore(today);
            long doneMembers = members.stream().filter(m -> doneUsers.containsKey(m.getId())).count();

            taskStatuses.add(new TaskStatus_24133033(task, done, myDoneDate, overdue, doneMembers, members.size()));
            if (done) {
                myDone++;
            } else if (overdue) {
                myOverdueCount++;
                myOverdueAmount += task.getAmount();
            }
        }
        data.setTasks(taskStatuses);

        // 3b. Thống kê cá nhân
        data.setMyTaskTotal(tasks.size());
        data.setMyTaskDone(myDone);
        data.setMyOverdueCount(myOverdueCount);
        data.setMyOverdueAmount(myOverdueAmount);
        data.setMyPaidAmount(transactionRepository.sumAmountByUserAndTypeBetween(
                user.getId(), TransactionType_24133033.THU, from, to));

        // 3c. Thống kê theo thành viên
        Map<Long, MemberStat_24133033> memberStats = new LinkedHashMap<>();
        for (User_24133033 m : members) {
            memberStats.put(m.getId(), new MemberStat_24133033(m, tasks.size()));
        }
        for (Task_24133033 task : tasks) {
            Map<Long, LocalDate> doneUsers = doneByTask.getOrDefault(task.getId(), Collections.emptyMap());
            for (Long doneUserId : doneUsers.keySet()) {
                MemberStat_24133033 stat = memberStats.get(doneUserId);
                if (stat != null) {
                    stat.addDone(task.getAmount());
                }
            }
        }
        List<MemberStat_24133033> memberStatList = new ArrayList<>(memberStats.values());
        memberStatList.sort(Comparator.comparingLong(MemberStat_24133033::getDoneCount).reversed()
                .thenComparing(s -> s.getUser().getFullName()));
        data.setMemberStats(memberStatList);

        // 4. Thu - chi theo từng tháng trong khoảng lọc
        data.setMonthlyStats(buildMonthlyStats(transactions, from, to));

        return data;
    }

    private List<MonthlyStat_24133033> buildMonthlyStats(List<Transaction_24133033> transactions,
                                                       LocalDate from, LocalDate to) {
        Map<YearMonth, MonthlyStat_24133033> byMonth = new LinkedHashMap<>();
        for (YearMonth m = YearMonth.from(from); !m.isAfter(YearMonth.from(to)); m = m.plusMonths(1)) {
            byMonth.put(m, new MonthlyStat_24133033(m));
        }
        for (Transaction_24133033 t : transactions) {
            MonthlyStat_24133033 stat = byMonth.get(YearMonth.from(t.getTransactionDate()));
            if (stat == null) {
                continue;
            }
            if (Objects.equals(t.getType(), TransactionType_24133033.THU)) {
                stat.addIncome(t.getAmount());
            } else {
                stat.addExpense(t.getAmount());
            }
        }
        return new ArrayList<>(byMonth.values());
    }
}
