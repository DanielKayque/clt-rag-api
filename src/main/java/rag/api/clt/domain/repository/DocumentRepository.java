package rag.api.clt.domain.repository;

import rag.api.clt.domain.model.Document;

import java.util.UUID;

public interface DocumentRepository {

    UUID save(Document document);
}
