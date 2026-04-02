package gov.mgnrega.mis.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkerSummaryDto {
    private Long id;
    private String jobCardNumber;
    private String name;
    private String gender;
    private String category;
    private String state;
    private String district;
    private String block;
    private String gramPanchayat;
    private String village;
    private String phone;
    private String bankName;
    private Integer totalDaysWorked;
    private Double totalWagesEarned;
    private Boolean active;
    private LocalDate registrationDate;
}
