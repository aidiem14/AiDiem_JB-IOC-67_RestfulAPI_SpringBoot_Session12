package springboot.medicalsuppliesmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import springboot.medicalsuppliesmanagement.model.entity.MedicalSupply;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalSupplyRepository extends JpaRepository<MedicalSupply, Long> {
    List<MedicalSupply> findByIsDeletedFalse();
    List<MedicalSupply> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name);
    Optional<MedicalSupply> findByIdAndIsDeletedFalse(Long id);
}
