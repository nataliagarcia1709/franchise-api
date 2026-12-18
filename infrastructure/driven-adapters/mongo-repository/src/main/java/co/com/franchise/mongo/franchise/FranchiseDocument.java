package co.com.franchise.mongo.franchise;

import co.com.franchise.model.franchise.Franchise;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "franchises")
public class FranchiseDocument {

    @Id
    private String id;
    private String name;

    public static FranchiseDocument fromEntity(Franchise franchise) {
        return FranchiseDocument.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .build();
    }

    public Franchise toEntity() {
        return Franchise.builder()
                .id(id)
                .name(name)
                .build();
    }
}
