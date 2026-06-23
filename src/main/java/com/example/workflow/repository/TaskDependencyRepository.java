package com.example.workflow.repository;

import com.example.workflow.domain.TaskDependency;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskDependencyRepository extends JpaRepository<TaskDependency, Long> {

    List<TaskDependency> findByWorkflowId(Long workflowId);

    long countByWorkflowId(Long workflowId);

    boolean existsByWorkflowIdAndPredecessorIdAndSuccessorId(
            Long workflowId, Long predecessorId, Long successorId);

    Optional<TaskDependency> findByWorkflowIdAndId(Long workflowId, Long id);

    List<TaskDependency> findByWorkflowIdAndSuccessorId(Long workflowId, Long successorId);

    List<TaskDependency> findByWorkflowIdAndPredecessorId(Long workflowId, Long predecessorId);

    @Query("""
            SELECT d FROM TaskDependency d
            JOIN FETCH d.predecessor
            JOIN FETCH d.successor
            WHERE d.workflow.id = :workflowId
            """)
    List<TaskDependency> findByWorkflowIdWithTasks(@Param("workflowId") Long workflowId);

    @Query("""
            SELECT d.predecessor.id FROM TaskDependency d
            WHERE d.workflow.id = :workflowId AND d.successor.id = :successorId
            """)
    List<Long> findPredecessorIdsByWorkflowIdAndSuccessorId(
            @Param("workflowId") Long workflowId,
            @Param("successorId") Long successorId);

    @Query("""
            SELECT d.successor.id FROM TaskDependency d
            WHERE d.workflow.id = :workflowId AND d.predecessor.id = :predecessorId
            """)
    List<Long> findSuccessorIdsByWorkflowIdAndPredecessorId(
            @Param("workflowId") Long workflowId,
            @Param("predecessorId") Long predecessorId);
}
