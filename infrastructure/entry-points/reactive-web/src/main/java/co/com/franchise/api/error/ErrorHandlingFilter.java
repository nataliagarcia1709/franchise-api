package co.com.franchise.api.error;

import co.com.franchise.api.dto.ErrorResponse;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.exception.TechnicalException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFilterFunction;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ErrorHandlingFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

    @Override
    public Mono<ServerResponse> filter(ServerRequest request, HandlerFunction<ServerResponse> next) {
        return next.handle(request)
                .onErrorResume(BusinessException.class, this::handleBusinessError)
                .onErrorResume(TechnicalException.class, this::handleTechnicalError)
                .onErrorResume(ServerWebInputException.class, error -> buildResponse(
                        HttpStatus.BAD_REQUEST, new ErrorResponse("REQ-001", "Malformed request body")))
                .onErrorResume(error -> handleUnexpectedError(request, error));
    }

    private Mono<ServerResponse> handleBusinessError(BusinessException error) {
        BusinessErrorMessage errorMessage = error.getErrorMessage();
        return buildResponse(statusFor(errorMessage),
                new ErrorResponse(errorMessage.getCode(), errorMessage.getMessage()));
    }

    private Mono<ServerResponse> handleTechnicalError(TechnicalException error) {
        log.warn("Technical error: {}", error.getMessage(), error.getCause());
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE,
                new ErrorResponse(error.getErrorMessage().getCode(), error.getErrorMessage().getMessage()));
    }

    private Mono<ServerResponse> handleUnexpectedError(ServerRequest request, Throwable error) {
        log.error("Unexpected error on {} {}", request.method(), request.path(), error);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, new ErrorResponse("SYS-001", "Unexpected error"));
    }

    private HttpStatus statusFor(BusinessErrorMessage errorMessage) {
        return switch (errorMessage) {
            case FRANCHISE_NOT_FOUND, BRANCH_NOT_FOUND, PRODUCT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_NAME, INVALID_STOCK -> HttpStatus.BAD_REQUEST;
        };
    }

    private Mono<ServerResponse> buildResponse(HttpStatus status, ErrorResponse body) {
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }
}
