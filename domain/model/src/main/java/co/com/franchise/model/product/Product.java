package co.com.franchise.model.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Product {
    private final String id;
    private final String name;
    private final Integer stock;
    private final String branchId;
}
