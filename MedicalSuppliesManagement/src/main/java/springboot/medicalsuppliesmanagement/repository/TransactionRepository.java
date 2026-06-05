package springboot.medicalsuppliesmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import springboot.medicalsuppliesmanagement.model.dto.response.DailyExportResponse;
import springboot.medicalsuppliesmanagement.model.dto.response.TopExportResponse;
import springboot.medicalsuppliesmanagement.model.entity.Transaction;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT new springboot.medicalsuppliesmanagement.model.dto.response.DailyExportResponse(t.supply.id, t.supply.name, SUM(t.amount)) " +
            "FROM Transaction t " +
            "WHERE t.type = 'EXPORT' AND t.createdAt >= :startOfDay " +
            "GROUP BY t.supply.id, t.supply.name")
    List<DailyExportResponse> findDailyExports(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT new springboot.medicalsuppliesmanagement.model.dto.response.TopExportResponse(t.supply.name, SUM(t.amount)) " +
            "FROM Transaction t " +
            "WHERE t.type = 'EXPORT' " +
            "GROUP BY t.supply.name " +
            "ORDER BY SUM(t.amount) DESC")
    List<TopExportResponse> findTopExports();
}
