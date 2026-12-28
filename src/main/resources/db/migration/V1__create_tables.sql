CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE document (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title         TEXT NOT NULL,
    document_type TEXT NOT NULL,
    source_url    TEXT NOT NULL,
    collected_at  DATE NOT NULL
);

CREATE TABLE document_chunk (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL REFERENCES document (id),
    reference   TEXT NOT NULL,
    content     TEXT NOT NULL,
    in_force    BOOLEAN NOT NULL DEFAULT TRUE,
    embedding   VECTOR(1024) NOT NULL
);

CREATE INDEX idx_document_chunk_document_id ON document_chunk (document_id);
