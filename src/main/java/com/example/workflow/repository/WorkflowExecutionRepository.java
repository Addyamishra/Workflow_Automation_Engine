package com.example.workflow.repository;

import com.example.workflow.domain.WorkflowExecution;
import com.example.workflow.enums.ExecutionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, Long> {

    Optional<WorkflowExecution> findByIdAndStatus(Long id, ExecutionStatus status);

    List<WorkflowExecution> findByWorkflowIdOrderByCreatedAtDesc(Long workflowId);

    Page<WorkflowExecution> findByWorkflowId(Long workflowId, Pageable pageable);

    List<WorkflowExecution> findByWorkflowIdAndStatus(Long workflowId, ExecutionStatus status);

    boolean existsByWorkflowIdAndStatusIn(Long workflowId, List<ExecutionStatus> statuses);

    long countByWorkflowIdAndStatus(Long workflowId, ExecutionStatus status);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE WorkflowExecution we
            SET we.status = :newStatus,
                we.finishedAt = :finishedAt,
                we.errorMessage = :errorMessage
            WHERE we.id = :executionId AND we.status = :currentStatus
            """)
    int updateStatus(
            @Param("executionId") Long executionId,
            @Param("currentStatus") ExecutionStatus currentStatus,
            @Param("newStatus") ExecutionStatus newStatus,
            @Param("finishedAt") Instant finishedAt,
            @Param("errorMessage") String errorMessage);
}
