package springboot.medicalsuppliesmanagement.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "medical_supplies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class MedicalSupply {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medical_supply_id")
    private Long id;

    @Column(name = "medical_supply_name", nullable = false)
    private String name;

    @Column(name = "medical_supply_specification", nullable = false)
    private String specification;

    @Column(name = "medical_supply_provider",  nullable = false)
    private String provider;

    @Builder.Default
    private Integer quantity = 0;

    @Builder.Default
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
}
