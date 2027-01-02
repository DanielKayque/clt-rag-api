package rag.api.clt.adapters.in.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import rag.api.clt.features.port.out.ai.AnswerGenerationException;
import rag.api.clt.features.port.out.ai.EmbeddingGenerationException;
import rag.api.clt.features.usecase.article.NoArticlesFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> methodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList()
                .toString();

        return response(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> methodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        return response(HttpStatus.BAD_REQUEST, "Invalid value for " + ex.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> httpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return response(HttpStatus.BAD_REQUEST, "Request body is missing or is not valid JSON");
    }

    @ExceptionHandler(NoArticlesFoundException.class)
    public ResponseEntity<ErrorResponseDto> noArticlesFoundException(NoArticlesFoundException ex) {
        return response(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    @ExceptionHandler(EmbeddingGenerationException.class)
    public ResponseEntity<ErrorResponseDto> embeddingGenerationException(EmbeddingGenerationException ex) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "Embedding service is unavailable, try again later");
    }

    @ExceptionHandler(AnswerGenerationException.class)
    public ResponseEntity<ErrorResponseDto> answerGenerationException(AnswerGenerationException ex) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "Answer service is unavailable, try again later");
    }

    private static ResponseEntity<ErrorResponseDto> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponseDto(status.value(), message));
    }
}
