package gov.mgnrega.mis.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkDashboardStatsDto {

    // Work counts
    private long totalWorks;
    private long sanctionedWorks;
    private long inProgressWorks;
    private long completedWorks;
    private long suspendedWorks;

    // Employment
    private long totalWorkers;
    private long activeWorkers;
    private long totalManDays;
    private long completedManDays;
    private double manDaysProgress;

    // Financial
    private double totalEstimatedCost;
    private double totalExpenditure;
    private double financialUtilization;

    // Payment stats
    private long totalPayments;
    private long pendingPayments;
    private long processedPayments;
    private long creditedPayments;
    private long failedPayments;
    private double totalDisbursed;
    private double totalPending;

    // Inclusion metrics
    private long womenWorkers;
    private double womenPercentage;
    private long scWorkers;
    private long stWorkers;

    // Breakdowns
    private Map<String, Long> worksByCategory;
    private Map<String, Long> worksByStatus;
    private List<DistrictWorkStatsDto> districtWorkStats;
    private List<WorkSummaryDto> recentWorks;
    private List<WorkSummaryDto> delayedWorks;

    // State comparison (for national view)
    private List<StateWorkStatsDto> stateStats;

    private String lastUpdated;
}
