package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "branches")
public class BranchDocument {

    @Id
    private String id;
    private String name;
    @Indexed
    private String franchiseId;

    public static BranchDocument fromEntity(Branch branch) {
        return BranchDocument.builder()
                .id(branch.getId())
                .name(branch.getName())
                .franchiseId(branch.getFranchiseId())
                .build();
    }

    public Branch toEntity() {
        return Branch.builder()
                .id(id)
                .name(name)
                .franchiseId(franchiseId)
                .build();
    }
}
