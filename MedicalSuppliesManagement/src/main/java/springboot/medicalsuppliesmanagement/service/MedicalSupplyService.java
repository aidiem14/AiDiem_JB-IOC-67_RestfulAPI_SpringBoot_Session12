package springboot.medicalsuppliesmanagement.service;

import springboot.medicalsuppliesmanagement.model.dto.request.AmountRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyCreateRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyUpdateRequest;
import springboot.medicalsuppliesmanagement.model.dto.response.DailyExportResponse;
import springboot.medicalsuppliesmanagement.model.dto.response.TopExportResponse;
import springboot.medicalsuppliesmanagement.model.entity.MedicalSupply;

import java.util.List;

public interface MedicalSupplyService {
    MedicalSupply createSupply(SupplyCreateRequest request);
    MedicalSupply updateSupply(Long id, SupplyUpdateRequest request);
    void softDeleteSupply(Long id);
    List<MedicalSupply> getAllActiveSupplies();
    List<MedicalSupply> searchByName(String name);
    void exportSupply(Long id, AmountRequest request);
    void importSupply(Long id, AmountRequest request);
    List<DailyExportResponse> getDailyExportStatistics();
    TopExportResponse getTopExportStatistics();
}
