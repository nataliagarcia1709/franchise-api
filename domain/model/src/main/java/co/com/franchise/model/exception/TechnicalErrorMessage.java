package co.com.franchise.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalErrorMessage {
    DATABASE_UNAVAILABLE("SYS-002", "Database temporarily unavailable");

    private final String code;
    private final String message;
}
