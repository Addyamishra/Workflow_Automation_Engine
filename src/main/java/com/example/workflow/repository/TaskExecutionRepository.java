package com.example.workflow.repository;

import com.example.workflow.domain.TaskExecution;
import com.example.workflow.enums.ExecutionStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskExecutionRepository extends JpaRepository<TaskExecution, Long> {

    List<TaskExecution> findByWorkflowExecutionIdOrderByIdAsc(Long workflowExecutionId);

    List<TaskExecution> findByWorkflowExecutionIdAndStatus(
            Long workflowExecutionId, ExecutionStatus status);

    List<TaskExecution> findByWorkflowExecutionIdAndStatusIn(
            Long workflowExecutionId, Collection<ExecutionStatus> statuses);

    Optional<TaskExecution> findByWorkflowExecutionIdAndId(Long workflowExecutionId, Long id);

    Optional<TaskExecution> findByWorkflowExecutionIdAndTaskId(Long workflowExecutionId, Long taskId);

    long countByWorkflowExecutionId(Long workflowExecutionId);

    long countByWorkflowExecutionIdAndStatus(Long workflowExecutionId, ExecutionStatus status);

    boolean existsByWorkflowExecutionIdAndStatus(Long workflowExecutionId, ExecutionStatus status);

    @Query("""
            SELECT te FROM TaskExecution te
            JOIN FETCH te.task
            WHERE te.workflowExecution.id = :executionId
            ORDER BY te.id ASC
            """)
    List<TaskExecution> findByWorkflowExecutionIdWithTask(@Param("executionId") Long executionId);

    @Query("""
            SELECT te.task.id FROM TaskExecution te
            WHERE te.workflowExecution.id = :executionId
            AND te.status = com.example.workflow.enums.ExecutionStatus.SUCCESS
            """)
    List<Long> findCompletedTaskIdsByWorkflowExecutionId(@Param("executionId") Long executionId);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE TaskExecution te
            SET te.status = com.example.workflow.enums.ExecutionStatus.CANCELLED
            WHERE te.workflowExecution.id = :executionId
            AND te.status = com.example.workflow.enums.ExecutionStatus.PENDING
            """)
    int cancelPendingByWorkflowExecutionId(@Param("executionId") Long executionId);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE TaskExecution te
            SET te.status = :newStatus
            WHERE te.id = :taskExecutionId AND te.status = :currentStatus
            """)
    int updateStatus(
            @Param("taskExecutionId") Long taskExecutionId,
            @Param("currentStatus") ExecutionStatus currentStatus,
            @Param("newStatus") ExecutionStatus newStatus);
}
