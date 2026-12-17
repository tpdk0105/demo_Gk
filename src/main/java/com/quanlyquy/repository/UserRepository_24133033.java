package com.quanlyquy.repository;

import com.quanlyquy.entity.Role_24133033;
import com.quanlyquy.entity.User_24133033;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository_24133033 extends JpaRepository<User_24133033, Long> {

    Optional<User_24133033> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User_24133033> findByRoleOrderByFullNameAsc(Role_24133033 role);

    long countByRole(Role_24133033 role);
}
