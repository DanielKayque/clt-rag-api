package rag.api.clt.adapters.out.persistence;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import rag.api.clt.domain.model.Document;
import rag.api.clt.domain.repository.DocumentRepository;
import rag.api.clt.TestcontainersConfiguration;

import java.time.LocalDate;
import java.util.UUID;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
public class DocumentRepositoryTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private DocumentRepository repository;

    private Document document;

    @BeforeEach
    void setUp(){
        document = new Document(
                "CLT",
                "LAW",
                "http://palaciodoplanalto.com",
                LocalDate.now()
        );
    }

    @Test
    void shouldInsertDocumentWithSuccessfully(){
        UUID id = repository.save(document);

        String title = jdbcClient.sql("SELECT title FROM document WHERE id = :id")
                .param("id", id)
                .query(String.class)
                .single();

        Assertions.assertEquals("CLT", title);
    }
}
