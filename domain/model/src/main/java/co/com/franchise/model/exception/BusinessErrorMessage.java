package co.com.franchise.model.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorMessage {
    FRANCHISE_NOT_FOUND("FRN-001", "Franchise not found"),
    BRANCH_NOT_FOUND("BRN-001", "Branch not found"),
    PRODUCT_NOT_FOUND("PRD-001", "Product not found"),
    INVALID_NAME("VAL-001", "Name must not be blank"),
    INVALID_STOCK("VAL-002", "Stock must be zero or greater");

    private final String code;
    private final String message;
}
