package com.elearning.repository;

import com.elearning.entity.Project;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findAllByOrderByIdDesc();
    List<Project> findByCreatedByOrderByIdDesc(User createdBy);
}
