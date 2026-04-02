package gov.mgnrega.mis.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistrictWorkStatsDto {
    private String district;
    private long totalWorks;
    private long inProgressWorks;
    private long completedWorks;
    private long totalWorkers;
    private double avgPhysicalProgress;
    private double expenditure;
}
