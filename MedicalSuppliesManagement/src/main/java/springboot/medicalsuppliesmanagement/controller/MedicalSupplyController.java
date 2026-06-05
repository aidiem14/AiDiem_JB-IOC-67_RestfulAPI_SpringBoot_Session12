package springboot.medicalsuppliesmanagement.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springboot.medicalsuppliesmanagement.model.dto.request.AmountRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyCreateRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyUpdateRequest;
import springboot.medicalsuppliesmanagement.model.dto.response.ApiResponse;
import springboot.medicalsuppliesmanagement.model.dto.response.DailyExportResponse;
import springboot.medicalsuppliesmanagement.model.dto.response.TopExportResponse;
import springboot.medicalsuppliesmanagement.model.entity.MedicalSupply;
import springboot.medicalsuppliesmanagement.service.MedicalSupplyService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
public class MedicalSupplyController {
    private final MedicalSupplyService supplyService;

    @PostMapping
    public ResponseEntity<ApiResponse<MedicalSupply>> createSupply(@RequestBody SupplyCreateRequest request) {
        MedicalSupply supply = supplyService.createSupply(request);
        ApiResponse<MedicalSupply> response = ApiResponse.<MedicalSupply>builder()
                .status(HttpStatus.CREATED.value())
                .message("Tạo mới vật tư thành công.")
                .data(supply)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicalSupply>> updateSupply(
            @PathVariable Long id,
            @RequestBody SupplyUpdateRequest request) {
        MedicalSupply updatedSupply = supplyService.updateSupply(id, request);
        ApiResponse<MedicalSupply> response = ApiResponse.<MedicalSupply>builder()
                .status(HttpStatus.OK.value())
                .message("Cập nhật thông tin vật tư thành công.")
                .data(updatedSupply)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupply(@PathVariable Long id) {
        supplyService.softDeleteSupply(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalSupply>>> getAllSupplies() {
        List<MedicalSupply> supplies = supplyService.getAllActiveSupplies();
        ApiResponse<List<MedicalSupply>> response = ApiResponse.<List<MedicalSupply>>builder()
                .status(HttpStatus.OK.value())
                .message("Lấy danh sách vật tư hiện có thành công.")
                .data(supplies)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MedicalSupply>>> searchSupplies(@RequestParam("name") String name) {
        List<MedicalSupply> supplies = supplyService.searchByName(name);
        ApiResponse<List<MedicalSupply>> response = ApiResponse.<List<MedicalSupply>>builder()
                .status(HttpStatus.OK.value())
                .message("Kết quả tìm kiếm vật tư.")
                .data(supplies)
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<Void>> exportSupply(
            @PathVariable Long id,
            @RequestBody AmountRequest request) {
        supplyService.exportSupply(id, request);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("Xuất kho vật tư thành công.")
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<Void>> importSupply(
            @PathVariable Long id,
            @RequestBody AmountRequest request) {
        supplyService.importSupply(id, request);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("Nhập kho vật tư thành công.")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<DailyExportResponse>>> getDailyExportStatistics() {
        List<DailyExportResponse> statistics = supplyService.getDailyExportStatistics();
        ApiResponse<List<DailyExportResponse>> response = ApiResponse.<List<DailyExportResponse>>builder()
                .status(HttpStatus.OK.value())
                .message("Thống kê số lượng xuất kho hôm nay.")
                .data(statistics)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<TopExportResponse>> getTopExportStatistics() {
        TopExportResponse statistics = supplyService.getTopExportStatistics();
        ApiResponse<TopExportResponse> response = ApiResponse.<TopExportResponse>builder()
                .status(HttpStatus.OK.value())
                .message("Vật tư được xuất kho nhiều nhất.")
                .data(statistics)
                .build();
        return ResponseEntity.ok(response);
    }
}
