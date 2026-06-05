package springboot.medicalsuppliesmanagement.model.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupplyUpdateRequest {
    private Long id;
    private String name;
    private String specification;
    private String provider;
    private Integer quantity;
}
