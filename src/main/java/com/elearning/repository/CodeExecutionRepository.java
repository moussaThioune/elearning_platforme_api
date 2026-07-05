package com.elearning.repository;

import com.elearning.entity.CodeExecution;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CodeExecutionRepository extends JpaRepository<CodeExecution, Long> {
    List<CodeExecution> findByUserOrderByExecutedAtDesc(User user);
}
