package rag.api.clt.features.usecase.article;

public class NoArticlesFoundException extends RuntimeException {
    public NoArticlesFoundException(String message) {
        super(message);
    }
}
