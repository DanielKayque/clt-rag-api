package rag.api.clt.domain.repository;

import rag.api.clt.domain.model.Document;

public interface DocumentRepository {

    Document save(Document document);
}
