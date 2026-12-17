package com.quanlyquy.repository;

import com.quanlyquy.entity.Task_24133033;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository_24133033 extends JpaRepository<Task_24133033, Long> {

    /** Các nhiệm vụ có hạn nằm trong khoảng [from, to]. */
    List<Task_24133033> findByDueDateBetweenOrderByDueDateAsc(LocalDate from, LocalDate to);
}
