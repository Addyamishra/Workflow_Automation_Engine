package com.example.workflow.repository;

import com.example.workflow.domain.ExecutionLog;
import com.example.workflow.enums.LogLevel;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {

    List<ExecutionLog> findByWorkflowExecutionIdOrderByCreatedAtAsc(Long workflowExecutionId);

    Page<ExecutionLog> findByWorkflowExecutionId(Long workflowExecutionId, Pageable pageable);

    List<ExecutionLog> findByWorkflowExecutionIdAndTaskExecutionIdOrderByCreatedAtAsc(
            Long workflowExecutionId, Long taskExecutionId);

    List<ExecutionLog> findByWorkflowExecutionIdAndLevelOrderByCreatedAtAsc(
            Long workflowExecutionId, LogLevel level);

    long countByWorkflowExecutionId(Long workflowExecutionId);
}
