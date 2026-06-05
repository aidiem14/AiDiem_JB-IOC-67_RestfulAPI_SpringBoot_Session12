package springboot.medicalsuppliesmanagement.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DailyExportResponse {
    private Long supplyId;
    private String supplyName;
    private Long totalExportedToday;
}
