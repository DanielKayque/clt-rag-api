package rag.api.clt.domain;

import rag.api.clt.domain.model.ArticleChunk;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ArticleChunker {

    private static final Pattern ARTICLE_START = Pattern.compile("^Art\\. \\d+(-[A-Z])?");

    public List<ArticleChunk> split(String text) {
        List<ArticleChunk> chunks = new ArrayList<>();
        String reference = null;
        StringBuilder content = new StringBuilder();

        for (String line : text.lines().toList()) {
            Matcher matcher = ARTICLE_START.matcher(line);

            if (matcher.find()) {
                if (reference != null) {
                    chunks.add(new ArticleChunk(reference, content.toString().strip()));
                }
                reference = matcher.group();
                content.setLength(0);
            }

            content.append(line).append("\n");
        }

        if (reference != null) {
            chunks.add(new ArticleChunk(reference, content.toString().strip()));
        }

        return chunks;
    }
}
