package com.elearning.repository;

import com.elearning.entity.Project;
import com.elearning.entity.ProjectCompletion;
import com.elearning.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ProjectCompletionRepository extends JpaRepository<ProjectCompletion, Long> {
    Optional<ProjectCompletion> findByUserAndProject(User user, Project project);
    void deleteByProjectId(Long projectId);
}
