package gov.mgnrega.mis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GrievanceSummaryDto {
    private Long id;
    private String grievanceNumber;
    private String complainantName;
    private String district;
    private String state;
    private String category;
    private String grievanceType;
    private String status;
    private String priority;
    private String description;
    private LocalDateTime submittedAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime slaDeadline;
    private boolean slaBreached;
    private boolean escalated;
    private String assignedOfficerName;
    private int daysOpen;
}
