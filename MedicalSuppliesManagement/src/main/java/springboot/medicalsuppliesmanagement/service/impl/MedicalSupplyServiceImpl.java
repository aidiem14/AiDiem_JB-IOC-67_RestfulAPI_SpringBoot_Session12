package springboot.medicalsuppliesmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springboot.medicalsuppliesmanagement.exception.AppException;
import springboot.medicalsuppliesmanagement.model.dto.request.AmountRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyCreateRequest;
import springboot.medicalsuppliesmanagement.model.dto.request.SupplyUpdateRequest;
import springboot.medicalsuppliesmanagement.model.dto.response.DailyExportResponse;
import springboot.medicalsuppliesmanagement.model.dto.response.TopExportResponse;
import springboot.medicalsuppliesmanagement.model.entity.MedicalSupply;
import springboot.medicalsuppliesmanagement.model.entity.Transaction;
import springboot.medicalsuppliesmanagement.model.entity.TransactionType;
import springboot.medicalsuppliesmanagement.repository.MedicalSupplyRepository;
import springboot.medicalsuppliesmanagement.repository.TransactionRepository;
import springboot.medicalsuppliesmanagement.service.MedicalSupplyService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalSupplyServiceImpl implements MedicalSupplyService {
    private final MedicalSupplyRepository supplyRepository;
    private final TransactionRepository transactionRepository;

    private static final Logger historyLogger = LoggerFactory.getLogger("historyLogger");

    @Override
    @Transactional
    public MedicalSupply createSupply(SupplyCreateRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Tên vật tư không được bỏ trống.");
        }

        MedicalSupply supply = MedicalSupply.builder()
                .name(request.getName())
                .specification(request.getSpecification())
                .provider(request.getProvider())
                .quantity(0)
                .isDeleted(false)
                .build();

        MedicalSupply savedSupply = supplyRepository.save(supply);
        log.info("Đã tạo mới vật tư: [{}] với ID: [{}]", savedSupply.getName(), savedSupply.getId());
        return savedSupply;
    }

    @Override
    @Transactional
    public MedicalSupply updateSupply(Long id, SupplyUpdateRequest request) {
        if (request.getId() != null || request.getQuantity() != null) {
            log.warn("Client cố tình gửi dữ liệu cấm (id hoặc quantity) khi cập nhật vật tư ID: {}", id);
            throw new AppException(HttpStatus.BAD_REQUEST, "Không được phép thay đổi trường 'id' hoặc 'quantity' thông qua tính năng này.");
        }

        MedicalSupply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy vật tư yêu cầu cập nhật."));

        supply.setName(request.getName());
        supply.setSpecification(request.getSpecification());
        supply.setProvider(request.getProvider());

        return supplyRepository.save(supply);
    }

    @Override
    @Transactional
    public void softDeleteSupply(Long id) {
        MedicalSupply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Vật tư không tồn tại hoặc đã bị xóa trước đó."));

        supply.setIsDeleted(true);
        supplyRepository.save(supply);
    }

    @Override
    public List<MedicalSupply> getAllActiveSupplies() {
        List<MedicalSupply> supplies = supplyRepository.findByIsDeletedFalse();
        log.debug("Số lượng bản ghi vật tư vừa truy vấn từ Database: {}", supplies.size());
        return supplies;
    }

    @Override
    public List<MedicalSupply> searchByName(String name) {
        List<MedicalSupply> supplies = supplyRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name);
        if (supplies.isEmpty()) {
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: [{}]", name);
        }
        return supplies;
    }

    @Override
    @Transactional
    public void exportSupply(Long id, AmountRequest request) {
        MedicalSupply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Vật tư không tồn tại."));

        int exportAmount = request.getAmount();
        if (supply.getQuantity() < exportAmount) {
            log.error("Thất bại khi xuất kho ID [{}]: Yêu cầu [{}], hiện có [{}]", id, exportAmount, supply.getQuantity());
            throw new AppException(HttpStatus.BAD_REQUEST, "Số lượng tồn kho không đủ để xuất");
        }

        supply.setQuantity(supply.getQuantity() - exportAmount);
        supplyRepository.save(supply);

        Transaction transaction = Transaction.builder()
                .supply(supply)
                .type(TransactionType.EXPORT)
                .amount(exportAmount)
                .build();
        transactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public void importSupply(Long id, AmountRequest request) {
        MedicalSupply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Vật tư không tồn tại."));

        int oldQuantity = supply.getQuantity();
        int importAmount = request.getAmount();

        supply.setQuantity(oldQuantity + importAmount);
        supplyRepository.save(supply);

        Transaction transaction = Transaction.builder()
                .supply(supply)
                .type(TransactionType.IMPORT)
                .amount(importAmount)
                .build();
        transactionRepository.save(transaction);

        historyLogger.info("Nhập kho ID [{}], số lượng [+{}] , tồn cũ [{}]", id, importAmount, oldQuantity);
    }

    @Override
    public List<DailyExportResponse> getDailyExportStatistics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        log.info("Thời điểm bắt đầu chạy thống kê: {}", startOfDay);

        List<DailyExportResponse> stats = transactionRepository.findDailyExports(startOfDay);

        log.info("Thời gian hoàn thành thống kê hàng ngày: {}", LocalDateTime.now());
        return stats;
    }

    @Override
    public TopExportResponse getTopExportStatistics() {
        List<TopExportResponse> list = transactionRepository.findTopExports();
        if (list.isEmpty()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Chưa có dữ liệu giao dịch để thống kê");
        }
        return list.get(0);
    }
}
