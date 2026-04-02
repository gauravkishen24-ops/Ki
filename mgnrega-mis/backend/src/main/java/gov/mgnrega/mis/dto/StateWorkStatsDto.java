package gov.mgnrega.mis.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StateWorkStatsDto {
    private String state;
    private long totalWorks;
    private long totalWorkers;
    private double totalExpenditure;
    private double avgProgress;
}
