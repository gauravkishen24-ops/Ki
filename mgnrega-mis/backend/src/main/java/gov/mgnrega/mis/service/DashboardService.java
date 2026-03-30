package gov.mgnrega.mis.service;

import gov.mgnrega.mis.dto.*;
import gov.mgnrega.mis.model.Grievance;
import gov.mgnrega.mis.model.GrievanceStatus;
import gov.mgnrega.mis.repository.GrievanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final GrievanceRepository grievanceRepository;

    public DashboardStatsDto getStats() {
        List<Grievance> all = grievanceRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        long total = all.size();
        long submitted = all.stream().filter(g -> g.getStatus() == GrievanceStatus.SUBMITTED).count();
        long acknowledged = all.stream().filter(g -> g.getStatus() == GrievanceStatus.ACKNOWLEDGED).count();
        long underInvestigation = all.stream().filter(g -> g.getStatus() == GrievanceStatus.UNDER_INVESTIGATION).count();
        long pendingAction = all.stream().filter(g -> g.getStatus() == GrievanceStatus.PENDING_ACTION).count();
        long resolved = all.stream().filter(g -> g.getStatus() == GrievanceStatus.RESOLVED).count();
        long closed = all.stream().filter(g -> g.getStatus() == GrievanceStatus.CLOSED).count();
        long escalated = all.stream().filter(g -> g.getStatus() == GrievanceStatus.ESCALATED).count();
        long rejected = all.stream().filter(g -> g.getStatus() == GrievanceStatus.REJECTED).count();
        long slaBreached = all.stream().filter(Grievance::isSlaBreached).count();

        long schemeRelated = all.stream().filter(g -> "SCHEME_RELATED".equals(g.getGrievanceType())).count();
        long workRelated = all.stream().filter(g -> "WORK_RELATED".equals(g.getGrievanceType())).count();

        long critical = all.stream().filter(g -> g.getPriority() != null && g.getPriority().name().equals("CRITICAL")).count();
        long high = all.stream().filter(g -> g.getPriority() != null && g.getPriority().name().equals("HIGH")).count();
        long medium = all.stream().filter(g -> g.getPriority() != null && g.getPriority().name().equals("MEDIUM")).count();
        long low = all.stream().filter(g -> g.getPriority() != null && g.getPriority().name().equals("LOW")).count();

        double resolutionRate = total > 0 ? (double) (resolved + closed) / total * 100 : 0;

        // Average resolution days
        OptionalDouble avgRes = all.stream()
                .filter(g -> g.getResolvedAt() != null)
                .mapToLong(g -> ChronoUnit.DAYS.between(g.getSubmittedAt(), g.getResolvedAt()))
                .average();

        // Category breakdown
        Map<String, Long> categoryBreakdown = all.stream()
                .filter(g -> g.getCategory() != null)
                .collect(Collectors.groupingBy(g -> g.getCategory().name(), Collectors.counting()));

        // Status breakdown
        Map<String, Long> statusBreakdown = all.stream()
                .filter(g -> g.getStatus() != null)
                .collect(Collectors.groupingBy(g -> g.getStatus().name(), Collectors.counting()));

        // District stats
        Map<String, List<Grievance>> byDistrict = all.stream()
                .collect(Collectors.groupingBy(Grievance::getDistrict));

        List<DistrictStatsDto> districtStats = byDistrict.entrySet().stream()
                .map(e -> {
                    List<Grievance> dg = e.getValue();
                    long dp = dg.stream().filter(g -> !Set.of(GrievanceStatus.RESOLVED, GrievanceStatus.CLOSED).contains(g.getStatus())).count();
                    long dr = dg.stream().filter(g -> Set.of(GrievanceStatus.RESOLVED, GrievanceStatus.CLOSED).contains(g.getStatus())).count();
                    long de = dg.stream().filter(Grievance::isEscalated).count();
                    return new DistrictStatsDto(e.getKey(), dg.size(), dp, dr, de);
                })
                .sorted(Comparator.comparingLong(DistrictStatsDto::getTotal).reversed())
                .limit(10)
                .collect(Collectors.toList());

        // Daily trend last 30 days
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<DailyTrendDto> dailyTrend = new ArrayList<>();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime from = date.atStartOfDay();
            LocalDateTime to = from.plusDays(1);
            long s = all.stream().filter(g -> !g.getSubmittedAt().isBefore(from) && g.getSubmittedAt().isBefore(to)).count();
            long r = all.stream().filter(g -> g.getResolvedAt() != null && !g.getResolvedAt().isBefore(from) && g.getResolvedAt().isBefore(to)).count();
            dailyTrend.add(new DailyTrendDto(date.format(fmt), s, r));
        }

        // Recent 10 grievances
        List<GrievanceSummaryDto> recent = all.stream()
                .sorted(Comparator.comparing(Grievance::getSubmittedAt).reversed())
                .limit(10)
                .map(g -> {
                    long daysOpen = ChronoUnit.DAYS.between(g.getSubmittedAt(), now);
                    return GrievanceSummaryDto.builder()
                            .id(g.getId())
                            .grievanceNumber(g.getGrievanceNumber())
                            .complainantName(g.getComplainantName())
                            .district(g.getDistrict())
                            .state(g.getState())
                            .category(g.getCategory() != null ? g.getCategory().name() : "")
                            .grievanceType(g.getGrievanceType())
                            .status(g.getStatus() != null ? g.getStatus().name() : "")
                            .priority(g.getPriority() != null ? g.getPriority().name() : "")
                            .description(g.getDescription().length() > 100 ? g.getDescription().substring(0, 100) + "..." : g.getDescription())
                            .submittedAt(g.getSubmittedAt())
                            .lastUpdatedAt(g.getLastUpdatedAt())
                            .slaDeadline(g.getSlaDeadline())
                            .slaBreached(g.isSlaBreached())
                            .escalated(g.isEscalated())
                            .assignedOfficerName(g.getAssignedOfficerName())
                            .daysOpen((int) daysOpen)
                            .build();
                })
                .collect(Collectors.toList());

        // SLA breached grievances
        List<GrievanceSummaryDto> slaBreachedList = all.stream()
                .filter(Grievance::isSlaBreached)
                .limit(10)
                .map(g -> {
                    long daysOpen = ChronoUnit.DAYS.between(g.getSubmittedAt(), now);
                    return GrievanceSummaryDto.builder()
                            .id(g.getId())
                            .grievanceNumber(g.getGrievanceNumber())
                            .complainantName(g.getComplainantName())
                            .district(g.getDistrict())
                            .status(g.getStatus() != null ? g.getStatus().name() : "")
                            .priority(g.getPriority() != null ? g.getPriority().name() : "")
                            .submittedAt(g.getSubmittedAt())
                            .slaDeadline(g.getSlaDeadline())
                            .slaBreached(true)
                            .daysOpen((int) daysOpen)
                            .build();
                })
                .collect(Collectors.toList());

        return DashboardStatsDto.builder()
                .totalGrievances(total)
                .submitted(submitted)
                .acknowledged(acknowledged)
                .underInvestigation(underInvestigation)
                .pendingAction(pendingAction)
                .resolved(resolved)
                .closed(closed)
                .escalated(escalated)
                .rejected(rejected)
                .slaBreached(slaBreached)
                .schemeRelated(schemeRelated)
                .workRelated(workRelated)
                .critical(critical)
                .high(high)
                .medium(medium)
                .low(low)
                .avgResolutionDays(avgRes.isPresent() ? avgRes.getAsDouble() : null)
                .resolutionRate(Math.round(resolutionRate * 10.0) / 10.0)
                .dailyTrend(dailyTrend)
                .districtStats(districtStats)
                .categoryBreakdown(categoryBreakdown)
                .statusBreakdown(statusBreakdown)
                .recentGrievances(recent)
                .slaBreachedGrievances(slaBreachedList)
                .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss")))
                .build();
    }
}
