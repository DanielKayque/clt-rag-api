package rag.api.clt.features.command.article;

import java.util.UUID;

public record ArticleRequestCommand(
        UUID documentId,
        String text
) {
}
