package com.example.workflow.repository;

import com.example.workflow.domain.Workflow;
import com.example.workflow.enums.WorkflowStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Optional<Workflow> findByIdAndStatus(Long id, WorkflowStatus status);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    List<Workflow> findByStatus(WorkflowStatus status);
}
