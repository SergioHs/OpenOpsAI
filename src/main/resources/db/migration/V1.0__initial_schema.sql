-- V1.0__initial_schema.sql
-- Initial schema for OpenOps AI

CREATE SCHEMA IF NOT EXISTS openops;
SET search_path TO openops, public;

-- Audit Log Table
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(50) NOT NULL,
    changes JSONB,
    actor VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at DESC);

-- Document Table (for RAG)
CREATE TABLE document (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(500),
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_document_source ON document(source);
CREATE INDEX idx_document_created_at ON document(created_at DESC);

-- Document Embedding (for semantic search)
CREATE TABLE document_embedding (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL REFERENCES document(id) ON DELETE CASCADE,
    embedding vector(768),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_document_embedding_document_id ON document_embedding(document_id);
CREATE INDEX idx_document_embedding_vector ON document_embedding USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- Execution Table (for tracking agent runs)
CREATE TABLE execution (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    input JSONB,
    output JSONB,
    error_message TEXT,
    duration_ms BIGINT,
    tokens_used JSONB,
    cost_usd DECIMAL(10, 6),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_execution_status ON execution(status);
CREATE INDEX idx_execution_created_at ON execution(created_at DESC);

-- Execution Steps (for detailed tracking)
CREATE TABLE execution_step (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    execution_id UUID NOT NULL REFERENCES execution(id) ON DELETE CASCADE,
    step_number INT NOT NULL,
    tool_name VARCHAR(255),
    input JSONB,
    output JSONB,
    error_message TEXT,
    duration_ms BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_execution_step_execution_id ON execution_step(execution_id);
CREATE INDEX idx_execution_step_number ON execution_step(execution_id, step_number);

-- Grant permissions to openops_user
GRANT ALL ON ALL TABLES IN SCHEMA openops TO openops_user;
GRANT ALL ON ALL SEQUENCES IN SCHEMA openops TO openops_user;
