package gov.mgnrega.mis.service;

import gov.mgnrega.mis.dto.*;
import gov.mgnrega.mis.model.*;
import gov.mgnrega.mis.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkService {

    private final WorkRepository workRepository;
    private final WorkerRepository workerRepository;
    private final PaymentRepository paymentRepository;

    public WorkDashboardStatsDto getWorkDashboardStats(String state) {
        List<Work> works = (state != null && !state.isBlank())
                ? workRepository.findByState(state)
                : workRepository.findAll();

        long totalWorks = works.size();
        long sanctioned = works.stream().filter(w -> w.getStatus() == WorkStatus.SANCTIONED).count();
        long inProgress = works.stream().filter(w -> w.getStatus() == WorkStatus.IN_PROGRESS).count();
        long completed = works.stream().filter(w -> w.getStatus() == WorkStatus.COMPLETED).count();
        long suspended = works.stream().filter(w -> w.getStatus() == WorkStatus.SUSPENDED).count();

        long totalWorkers = works.stream().mapToLong(w -> w.getWorkersEngaged() != null ? w.getWorkersEngaged() : 0).sum();
        long activeWorkers = works.stream()
                .filter(w -> w.getStatus() == WorkStatus.IN_PROGRESS)
                .mapToLong(w -> w.getWorkersEngaged() != null ? w.getWorkersEngaged() : 0).sum();

        long totalManDays = works.stream().mapToLong(w -> w.getSanctionedManDays() != null ? w.getSanctionedManDays() : 0).sum();
        long completedManDays = works.stream().mapToLong(w -> w.getCompletedManDays() != null ? w.getCompletedManDays() : 0).sum();
        double manDaysProgress = totalManDays > 0 ? (double) completedManDays / totalManDays * 100 : 0;

        double totalEstimated = works.stream().mapToDouble(w -> w.getEstimatedCost() != null ? w.getEstimatedCost() : 0).sum();
        double totalExpenditure = works.stream().mapToDouble(w -> w.getExpenditure() != null ? w.getExpenditure() : 0).sum();
        double financialUtil = totalEstimated > 0 ? totalExpenditure / totalEstimated * 100 : 0;

        long womenWorkers = works.stream().mapToLong(w -> w.getWomenWorkers() != null ? w.getWomenWorkers() : 0).sum();
        long scWorkers = works.stream().mapToLong(w -> w.getScWorkers() != null ? w.getScWorkers() : 0).sum();
        long stWorkers = works.stream().mapToLong(w -> w.getStWorkers() != null ? w.getStWorkers() : 0).sum();
        double womenPct = totalWorkers > 0 ? (double) womenWorkers / totalWorkers * 100 : 0;

        // Category breakdown
        Map<String, Long> byCategory = works.stream()
                .filter(w -> w.getCategory() != null)
                .collect(Collectors.groupingBy(w -> w.getCategory().name(), Collectors.counting()));

        // Status breakdown
        Map<String, Long> byStatus = works.stream()
                .filter(w -> w.getStatus() != null)
                .collect(Collectors.groupingBy(w -> w.getStatus().name(), Collectors.counting()));

        // District stats
        Map<String, List<Work>> byDistrict = works.stream().collect(Collectors.groupingBy(Work::getDistrict));
        List<DistrictWorkStatsDto> districtStats = byDistrict.entrySet().stream()
                .map(e -> {
                    List<Work> dw = e.getValue();
                    long distWorkers = dw.stream().mapToLong(w -> w.getWorkersEngaged() != null ? w.getWorkersEngaged() : 0).sum();
                    double avgProg = dw.stream().mapToDouble(w -> w.getPhysicalProgress() != null ? w.getPhysicalProgress() : 0).average().orElse(0);
                    double distExp = dw.stream().mapToDouble(w -> w.getExpenditure() != null ? w.getExpenditure() : 0).sum();
                    return DistrictWorkStatsDto.builder()
                            .district(e.getKey())
                            .totalWorks(dw.size())
                            .inProgressWorks(dw.stream().filter(w -> w.getStatus() == WorkStatus.IN_PROGRESS).count())
                            .completedWorks(dw.stream().filter(w -> w.getStatus() == WorkStatus.COMPLETED).count())
                            .totalWorkers(distWorkers)
                            .avgPhysicalProgress(Math.round(avgProg * 10.0) / 10.0)
                            .expenditure(distExp)
                            .build();
                })
                .sorted(Comparator.comparingLong(DistrictWorkStatsDto::getTotalWorks).reversed())
                .collect(Collectors.toList());

        // Recent 10 works
        List<WorkSummaryDto> recentWorks = works.stream()
                .sorted(Comparator.comparing(Work::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .map(this::toSummary)
                .collect(Collectors.toList());

        // Delayed works (expected completion passed but not completed)
        LocalDate today = LocalDate.now();
        List<WorkSummaryDto> delayedWorks = works.stream()
                .filter(w -> w.getExpectedCompletionDate() != null
                        && w.getExpectedCompletionDate().isBefore(today)
                        && w.getStatus() != WorkStatus.COMPLETED
                        && w.getStatus() != WorkStatus.CANCELLED)
                .limit(10)
                .map(this::toSummary)
                .collect(Collectors.toList());

        // Payment stats
        List<Payment> payments = (state != null && !state.isBlank())
                ? paymentRepository.findByState(state)
                : paymentRepository.findAll();

        long totalPay = payments.size();
        long pendingPay = payments.stream().filter(p -> p.getStatus() == PaymentStatus.PENDING || p.getStatus() == PaymentStatus.FTO_GENERATED).count();
        long processedPay = payments.stream().filter(p -> p.getStatus() == PaymentStatus.PROCESSED).count();
        long creditedPay = payments.stream().filter(p -> p.getStatus() == PaymentStatus.CREDITED).count();
        long failedPay = payments.stream().filter(p -> p.getStatus() == PaymentStatus.FAILED || p.getStatus() == PaymentStatus.REJECTED).count();
        double disbursed = payments.stream().filter(p -> p.getStatus() == PaymentStatus.CREDITED)
                .mapToDouble(p -> p.getAmount() != null ? p.getAmount() : 0).sum();
        double pendingAmt = payments.stream().filter(p -> p.getStatus() == PaymentStatus.PENDING)
                .mapToDouble(p -> p.getAmount() != null ? p.getAmount() : 0).sum();

        // State stats (for national view)
        List<StateWorkStatsDto> stateStats = workRepository.getStateWorkSummary().stream()
                .map(row -> StateWorkStatsDto.builder()
                        .state((String) row[0])
                        .totalWorks(((Number) row[1]).longValue())
                        .totalWorkers(((Number) row[2]).longValue())
                        .totalExpenditure(row[3] != null ? ((Number) row[3]).doubleValue() : 0)
                        .build())
                .collect(Collectors.toList());

        return WorkDashboardStatsDto.builder()
                .totalWorks(totalWorks)
                .sanctionedWorks(sanctioned)
                .inProgressWorks(inProgress)
                .completedWorks(completed)
                .suspendedWorks(suspended)
                .totalWorkers(totalWorkers)
                .activeWorkers(activeWorkers)
                .totalManDays(totalManDays)
                .completedManDays(completedManDays)
                .manDaysProgress(Math.round(manDaysProgress * 10.0) / 10.0)
                .totalEstimatedCost(totalEstimated)
                .totalExpenditure(totalExpenditure)
                .financialUtilization(Math.round(financialUtil * 10.0) / 10.0)
                .womenWorkers(womenWorkers)
                .womenPercentage(Math.round(womenPct * 10.0) / 10.0)
                .scWorkers(scWorkers)
                .stWorkers(stWorkers)
                .worksByCategory(byCategory)
                .worksByStatus(byStatus)
                .districtWorkStats(districtStats)
                .recentWorks(recentWorks)
                .delayedWorks(delayedWorks)
                .stateStats(stateStats)
                .totalPayments(totalPay)
                .pendingPayments(pendingPay)
                .processedPayments(processedPay)
                .creditedPayments(creditedPay)
                .failedPayments(failedPay)
                .totalDisbursed(disbursed)
                .totalPending(pendingAmt)
                .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss")))
                .build();
    }

    public List<WorkSummaryDto> getAllWorks(String state) {
        List<Work> works = (state != null && !state.isBlank())
                ? workRepository.findByState(state)
                : workRepository.findAll();
        return works.stream().map(this::toSummary).collect(Collectors.toList());
    }

    private WorkSummaryDto toSummary(Work w) {
        return WorkSummaryDto.builder()
                .id(w.getId())
                .workCode(w.getWorkCode())
                .workName(w.getWorkName())
                .category(w.getCategory() != null ? w.getCategory().name() : "")
                .status(w.getStatus() != null ? w.getStatus().name() : "")
                .state(w.getState())
                .district(w.getDistrict())
                .block(w.getBlock())
                .gramPanchayat(w.getGramPanchayat())
                .workersEngaged(w.getWorkersEngaged())
                .sanctionedManDays(w.getSanctionedManDays())
                .completedManDays(w.getCompletedManDays())
                .physicalProgress(w.getPhysicalProgress())
                .financialProgress(w.getFinancialProgress())
                .estimatedCost(w.getEstimatedCost())
                .expenditure(w.getExpenditure())
                .startDate(w.getStartDate())
                .expectedCompletionDate(w.getExpectedCompletionDate())
                .officerInCharge(w.getOfficerInCharge())
                .build();
    }
}
