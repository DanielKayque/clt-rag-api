package rag.api.clt.domain;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import rag.api.clt.domain.model.ArticleChunk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleChunkerTest {

    private final ArticleChunker chunker = new ArticleChunker();

    @Test
    void shouldSplitCorpusByArticle() throws IOException {
        String text = new ClassPathResource("corpus/clt-ferias.txt")
                .getContentAsString(StandardCharsets.UTF_8);

        List<ArticleChunk> chunks = chunker.split(text);

        assertThat(chunks).extracting(ArticleChunk::reference)
                .containsExactly("Art. 129", "Art. 130", "Art. 131", "Art. 132", "Art. 133", "Art. 134");
        assertThat(chunks.getLast().content()).endsWith("repouso semanal remunerado.");
    }

    @Test
    void shouldKeepParagraphsAndItemsWithTheirArticle() {
        String text = """
                Art. 1 - Primeiro:
                I - inciso;
                § 1º - Parágrafo.
                Art. 2 - Segundo.
                """;

        assertThat(chunker.split(text)).containsExactly(
                new ArticleChunk("Art. 1", "Art. 1 - Primeiro:\nI - inciso;\n§ 1º - Parágrafo."),
                new ArticleChunk("Art. 2", "Art. 2 - Segundo."));
    }

    @Test
    void shouldNotSplitOnCitationInsideSentence() {
        String text = "Art. 131 - Não será falta:\nI - nos casos do Art. 473;";

        assertThat(chunker.split(text)).containsExactly(new ArticleChunk("Art. 131", text));
    }

    @Test
    void shouldRecognizeArticleWithLetter() {
        assertThat(chunker.split("Art. 130 - Texto.\nArt. 130-A. Outro."))
                .extracting(ArticleChunk::reference)
                .containsExactly("Art. 130", "Art. 130-A");
    }

    @Test
    void shouldReturnEmptyListForEmptyText() {
        assertThat(chunker.split("")).isEmpty();
    }
}
