package co.com.franchise.usecase.validation;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import reactor.core.publisher.Mono;

public final class NameValidator {

    private NameValidator() {
    }

    public static Mono<String> validate(String name) {
        return Mono.justOrEmpty(name)
                .map(String::trim)
                .filter(trimmedName -> !trimmedName.isEmpty())
                .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.INVALID_NAME)));
    }
}
