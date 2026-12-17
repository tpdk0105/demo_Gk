package com.quanlyquy.service.impl;

import com.quanlyquy.dto.CategoryStat_24133033;
import com.quanlyquy.dto.DashboardData_24133033;
import com.quanlyquy.dto.MemberStat_24133033;
import com.quanlyquy.dto.MonthlyStat_24133033;
import com.quanlyquy.entity.ApprovalStatus_24133033;
import com.quanlyquy.entity.CategoryType_24133033;
import com.quanlyquy.entity.Project_24133033;
import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import com.quanlyquy.exception.NotFoundException_24133033;
import com.quanlyquy.repository.CategoryRepository_24133033;
import com.quanlyquy.repository.ProjectRepository_24133033;
import com.quanlyquy.repository.UserRepository_24133033;
import com.quanlyquy.service.DashboardService_24133033;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl_24133033 implements DashboardService_24133033 {

    /** Số nhiệm vụ gần nhất hiển thị trên Dashboard của Admin. */
    private static final int RECENT_LIMIT = 10;

    private final UserRepository_24133033 userRepository;
    private final ProjectRepository_24133033 projectRepository;
    private final CategoryRepository_24133033 categoryRepository;

    public DashboardServiceImpl_24133033(UserRepository_24133033 userRepository,
                                         ProjectRepository_24133033 projectRepository,
                                         CategoryRepository_24133033 categoryRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public long getFundBalance() {
        return projectRepository.sumApprovedAmountByType(CategoryType_24133033.THU)
                - projectRepository.sumApprovedAmountByType(CategoryType_24133033.CHI);
    }

    @Override
    public DashboardData_24133033 getDashboard(Long userId, LocalDate from, LocalDate to) {
        User_24133033 user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException_24133033("Không tìm thấy người dùng"));

        DashboardData_24133033 data = new DashboardData_24133033();
        data.setUser(user);
        data.setFrom(from);
        data.setTo(to);
        data.setFundBalance(getFundBalance());
        data.setMemberCount(userRepository.countByRole(Role_24133033.USER));
        data.setPendingCategoryCount(categoryRepository.countByStatus(ApprovalStatus_24133033.PENDING));

        List<Project_24133033> projects = projectRepository.findByTaskDateBetween(from, to);

        Map<YearMonth, MonthlyStat_24133033> monthly = new LinkedHashMap<>();
        for (YearMonth m = YearMonth.from(from); !m.isAfter(YearMonth.from(to)); m = m.plusMonths(1)) {
            monthly.put(m, new MonthlyStat_24133033(m));
        }
        Map<Long, CategoryStat_24133033> byCategory = new LinkedHashMap<>();
        Map<Long, MemberStat_24133033> byMember = new LinkedHashMap<>();
        List<Project_24133033> myProjects = new ArrayList<>();

        for (Project_24133033 p : projects) {
            boolean mine = Objects.equals(p.getUser().getId(), user.getId());
            boolean income = p.getCategory().getType() == CategoryType_24133033.THU;
            MemberStat_24133033 member = byMember.computeIfAbsent(p.getUser().getId(),
                    k -> new MemberStat_24133033(p.getUser()));
            member.addDeclared();
            if (mine) {
                myProjects.add(p);
                data.setMyCount(data.getMyCount() + 1);
            }

            switch (p.getStatus()) {
                case APPROVED -> {
                    data.setApprovedCount(data.getApprovedCount() + 1);
                    member.addApproved(income ? p.getAmount() : 0);
                    if (income) {
                        data.setTotalIncome(data.getTotalIncome() + p.getAmount());
                        monthly.get(YearMonth.from(p.getTaskDate())).addIncome(p.getAmount());
                    } else {
                        data.setTotalExpense(data.getTotalExpense() + p.getAmount());
                        monthly.get(YearMonth.from(p.getTaskDate())).addExpense(p.getAmount());
                    }
                    byCategory.computeIfAbsent(p.getCategory().getId(), k -> new CategoryStat_24133033(p.getCategory()))
                            .add(p.getAmount());
                    if (mine) {
                        data.setMyApprovedCount(data.getMyApprovedCount() + 1);
                        if (income) {
                            data.setMyPaidAmount(data.getMyPaidAmount() + p.getAmount());
                        }
                    }
                }
                case PENDING -> {
                    data.setPendingCount(data.getPendingCount() + 1);
                    member.addPending();
                    if (mine) {
                        data.setMyPendingCount(data.getMyPendingCount() + 1);
                        data.setMyPendingAmount(data.getMyPendingAmount() + p.getAmount());
                    }
                }
                case REJECTED -> {
                    data.setRejectedCount(data.getRejectedCount() + 1);
                    member.addRejected();
                    if (mine) {
                        data.setMyRejectedCount(data.getMyRejectedCount() + 1);
                    }
                }
            }
        }
        data.setProjectCount(projects.size());
        data.setMonthlyStats(new ArrayList<>(monthly.values()));

        List<CategoryStat_24133033> categoryStats = new ArrayList<>(byCategory.values());
        categoryStats.sort(Comparator.comparing((CategoryStat_24133033 c) -> c.getCategory().getType())
                .thenComparing(Comparator.comparingLong(CategoryStat_24133033::getAmount).reversed()));
        data.setCategoryStats(categoryStats);

        List<MemberStat_24133033> memberStats = new ArrayList<>(byMember.values());
        memberStats.removeIf(m -> m.getUser().isAdmin());
        memberStats.sort(Comparator.comparingLong(MemberStat_24133033::getPaidAmount).reversed()
                .thenComparing(m -> m.getUser().getFullName()));
        data.setMemberStats(memberStats);

        data.setMyProjects(myProjects);
        data.setRecentProjects(projects.stream().limit(RECENT_LIMIT).toList());
        return data;
    }
}
