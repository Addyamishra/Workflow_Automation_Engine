package com.example.workflow.repository;

import com.example.workflow.domain.Task;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByWorkflowIdOrderByNameAsc(Long workflowId);

    Optional<Task> findByWorkflowIdAndId(Long workflowId, Long id);

    boolean existsByWorkflowIdAndName(Long workflowId, String name);

    boolean existsByWorkflowIdAndNameAndIdNot(Long workflowId, String name, Long id);

    long countByWorkflowId(Long workflowId);

    @Query("""
            SELECT t FROM Task t
            WHERE t.workflow.id = :workflowId
            AND t.id NOT IN (
                SELECT d.successor.id FROM TaskDependency d WHERE d.workflow.id = :workflowId
            )
            """)
    List<Task> findRootTasksByWorkflowId(@Param("workflowId") Long workflowId);

    @Query("""
            SELECT t FROM Task t
            WHERE t.workflow.id = :workflowId
            AND t.id NOT IN (
                SELECT d.predecessor.id FROM TaskDependency d WHERE d.workflow.id = :workflowId
            )
            """)
    List<Task> findLeafTasksByWorkflowId(@Param("workflowId") Long workflowId);
}
