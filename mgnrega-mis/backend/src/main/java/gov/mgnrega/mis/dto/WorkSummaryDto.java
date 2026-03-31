package gov.mgnrega.mis.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkSummaryDto {
    private Long id;
    private String workCode;
    private String workName;
    private String category;
    private String status;
    private String state;
    private String district;
    private String block;
    private String gramPanchayat;
    private Integer workersEngaged;
    private Integer sanctionedManDays;
    private Integer completedManDays;
    private Double physicalProgress;
    private Double financialProgress;
    private Double estimatedCost;
    private Double expenditure;
    private LocalDate startDate;
    private LocalDate expectedCompletionDate;
    private String officerInCharge;
}
