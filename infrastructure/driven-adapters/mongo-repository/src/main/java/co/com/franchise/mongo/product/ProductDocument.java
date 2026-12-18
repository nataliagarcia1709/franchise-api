package co.com.franchise.mongo.product;

import co.com.franchise.model.product.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
@CompoundIndex(name = "branch_stock_idx", def = "{'branchId': 1, 'stock': -1}")
public class ProductDocument {

    @Id
    private String id;
    private String name;
    private Integer stock;
    private String branchId;

    public static ProductDocument fromEntity(Product product) {
        return ProductDocument.builder()
                .id(product.getId())
                .name(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranchId())
                .build();
    }

    public Product toEntity() {
        return Product.builder()
                .id(id)
                .name(name)
                .stock(stock)
                .branchId(branchId)
                .build();
    }
}
