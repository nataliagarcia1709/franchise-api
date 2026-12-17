package co.com.franchise.usecase.validation;

import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class NameValidatorTest {

    @Test
    void shouldReturnTrimmedNameWhenNameIsValid() {
        StepVerifier.create(NameValidator.validate("  Downtown  "))
                .expectNext("Downtown")
                .verifyComplete();
    }

    @Test
    void shouldFailWhenNameIsBlank() {
        StepVerifier.create(NameValidator.validate("   "))
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getErrorMessage() == BusinessErrorMessage.INVALID_NAME)
                .verify();
    }

    @Test
    void shouldFailWhenNameIsNull() {
        StepVerifier.create(NameValidator.validate(null))
                .expectErrorMatches(error -> error instanceof BusinessException exception
                        && exception.getErrorMessage() == BusinessErrorMessage.INVALID_NAME)
                .verify();
    }
}
