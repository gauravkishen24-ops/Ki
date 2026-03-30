package gov.mgnrega.mis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    // Summary counts
    private long totalGrievances;
    private long submitted;
    private long acknowledged;
    private long underInvestigation;
    private long pendingAction;
    private long resolved;
    private long closed;
    private long escalated;
    private long rejected;
    private long slaBreached;

    // Type breakdown
    private long schemeRelated;
    private long workRelated;

    // Priority breakdown
    private long critical;
    private long high;
    private long medium;
    private long low;

    // Averages
    private Double avgResolutionDays;
    private double resolutionRate;

    // Trend data (last 30 days)
    private List<DailyTrendDto> dailyTrend;

    // District-wise data
    private List<DistrictStatsDto> districtStats;

    // Category breakdown
    private Map<String, Long> categoryBreakdown;

    // Status breakdown
    private Map<String, Long> statusBreakdown;

    // Recent grievances
    private List<GrievanceSummaryDto> recentGrievances;

    // SLA metrics
    private List<GrievanceSummaryDto> slaBreachedGrievances;

    // Timestamp
    private String lastUpdated;
}
