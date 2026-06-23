CREATE TABLE workflows (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    status          VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    version         INT          NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_workflow_name (name)
);

CREATE TABLE tasks (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id     BIGINT       NOT NULL,
    name            VARCHAR(255) NOT NULL,
    task_type       VARCHAR(50)  NOT NULL,
    config_json     JSON         NOT NULL,
    retry_count     INT          NOT NULL DEFAULT 0,
    timeout_seconds INT          NOT NULL DEFAULT 300,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    UNIQUE KEY uk_task_workflow_name (workflow_id, name)
);

CREATE TABLE task_dependencies (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id         BIGINT NOT NULL,
    predecessor_task_id BIGINT NOT NULL,
    successor_task_id   BIGINT NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dep_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id) ON DELETE CASCADE,
    CONSTRAINT fk_dep_predecessor FOREIGN KEY (predecessor_task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    CONSTRAINT fk_dep_successor FOREIGN KEY (successor_task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    UNIQUE KEY uk_dep_edge (workflow_id, predecessor_task_id, successor_task_id),
    CONSTRAINT chk_no_self_loop CHECK (predecessor_task_id <> successor_task_id)
);

CREATE TABLE workflow_executions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_id      BIGINT       NOT NULL,
    workflow_version INT          NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    trigger_type     VARCHAR(20)  NOT NULL DEFAULT 'MANUAL',
    started_at       TIMESTAMP    NULL,
    finished_at      TIMESTAMP    NULL,
    error_message    TEXT,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exec_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id)
);

CREATE TABLE task_executions (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_execution_id BIGINT       NOT NULL,
    task_id               BIGINT       NOT NULL,
    task_name             VARCHAR(255) NOT NULL,
    status                VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    attempt               INT          NOT NULL DEFAULT 1,
    started_at            TIMESTAMP    NULL,
    finished_at           TIMESTAMP    NULL,
    output_json           JSON,
    error_message         TEXT,
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_exec_wf_exec FOREIGN KEY (workflow_execution_id) REFERENCES workflow_executions(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_exec_task FOREIGN KEY (task_id) REFERENCES tasks(id)
);

CREATE TABLE execution_logs (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    workflow_execution_id BIGINT       NOT NULL,
    task_execution_id     BIGINT       NULL,
    level                 VARCHAR(10)  NOT NULL,
    message               TEXT         NOT NULL,
    metadata_json         JSON,
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_wf_exec FOREIGN KEY (workflow_execution_id) REFERENCES workflow_executions(id) ON DELETE CASCADE,
    CONSTRAINT fk_log_task_exec FOREIGN KEY (task_execution_id) REFERENCES task_executions(id) ON DELETE CASCADE
);

CREATE INDEX idx_tasks_workflow ON tasks(workflow_id);
CREATE INDEX idx_deps_workflow ON task_dependencies(workflow_id);
CREATE INDEX idx_deps_predecessor ON task_dependencies(predecessor_task_id);
CREATE INDEX idx_deps_successor ON task_dependencies(successor_task_id);
CREATE INDEX idx_wf_exec_workflow ON workflow_executions(workflow_id);
CREATE INDEX idx_wf_exec_status ON workflow_executions(status);
CREATE INDEX idx_task_exec_wf_exec ON task_executions(workflow_execution_id);
CREATE INDEX idx_task_exec_status ON task_executions(status);
CREATE INDEX idx_logs_wf_exec ON execution_logs(workflow_execution_id);
CREATE INDEX idx_logs_task_exec ON execution_logs(task_execution_id);
