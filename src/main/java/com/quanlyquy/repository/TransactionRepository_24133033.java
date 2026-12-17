package com.quanlyquy.repository;

import com.quanlyquy.entity.Task_24133033;
import com.quanlyquy.entity.TransactionType_24133033;
import com.quanlyquy.entity.Transaction_24133033;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface TransactionRepository_24133033 extends JpaRepository<Transaction_24133033, Long> {

    /** Tổng tiền theo loại (THU/CHI) trong khoảng ngày. */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction_24133033 t "
            + "WHERE t.type = :type AND t.transactionDate BETWEEN :from AND :to")
    long sumAmountByTypeBetween(@Param("type") TransactionType_24133033 type,
                                @Param("from") LocalDate from,
                                @Param("to") LocalDate to);

    /** Tổng tiền theo loại (THU/CHI) từ trước đến nay, dùng để tính số dư quỹ. */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction_24133033 t WHERE t.type = :type")
    long sumAmountByType(@Param("type") TransactionType_24133033 type);

    /** Tổng tiền một thành viên đã đóng (THU) trong khoảng ngày. */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction_24133033 t "
            + "WHERE t.type = :type AND t.user.id = :userId AND t.transactionDate BETWEEN :from AND :to")
    long sumAmountByUserAndTypeBetween(@Param("userId") Long userId,
                                       @Param("type") TransactionType_24133033 type,
                                       @Param("from") LocalDate from,
                                       @Param("to") LocalDate to);

    /** Toàn bộ giao dịch trong khoảng ngày, mới nhất trước (nạp sẵn user và task). */
    @Query("SELECT t FROM Transaction_24133033 t LEFT JOIN FETCH t.user LEFT JOIN FETCH t.task "
            + "WHERE t.transactionDate BETWEEN :from AND :to "
            + "ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction_24133033> findAllBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Các giao dịch THU gắn với danh sách nhiệm vụ (để biết ai đã hoàn thành nhiệm vụ nào). */
    @Query("SELECT t FROM Transaction_24133033 t JOIN FETCH t.user JOIN FETCH t.task "
            + "WHERE t.type = :type AND t.task IN :tasks")
    List<Transaction_24133033> findByTypeAndTaskIn(@Param("type") TransactionType_24133033 type,
                                                  @Param("tasks") Collection<Task_24133033> tasks);
}
