package springboot.medicalsuppliesmanagement.model.dto.request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupplyCreateRequest {
    private String name;
    private String specification;
    private String provider;
}
