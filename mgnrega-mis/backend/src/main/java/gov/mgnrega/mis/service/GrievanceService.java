package gov.mgnrega.mis.service;

import gov.mgnrega.mis.dto.*;
import gov.mgnrega.mis.model.*;
import gov.mgnrega.mis.repository.GrievanceActivityRepository;
import gov.mgnrega.mis.repository.GrievanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GrievanceService {

    private final GrievanceRepository grievanceRepository;
    private final GrievanceActivityRepository activityRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final DashboardService dashboardService;

    @Transactional
    public Grievance submitGrievance(GrievanceSubmitRequest request) {
        String grievanceNumber = generateGrievanceNumber(request.getState(), request.getDistrict());

        Priority priority = request.getPriority() != null ? request.getPriority() : Priority.MEDIUM;

        Grievance grievance = Grievance.builder()
                .grievanceNumber(grievanceNumber)
                .complainantName(request.getComplainantName())
                .complainantPhone(request.getComplainantPhone())
                .complainantEmail(request.getComplainantEmail())
                .jobCardNumber(request.getJobCardNumber())
                .state(request.getState())
                .district(request.getDistrict())
                .block(request.getBlock())
                .gramPanchayat(request.getGramPanchayat())
                .category(request.getCategory())
                .grievanceType(request.getGrievanceType())
                .description(request.getDescription())
                .expectedResolution(request.getExpectedResolution())
                .priority(priority)
                .workId(request.getWorkId())
                .financialYear(request.getFinancialYear())
                .amountInvolved(request.getAmountInvolved())
                .build();

        grievance = grievanceRepository.save(grievance);

        GrievanceActivity activity = GrievanceActivity.builder()
                .grievance(grievance)
                .action("SUBMITTED")
                .performedBy(request.getComplainantName())
                .performedByRole("CITIZEN")
                .notes("Grievance submitted by citizen")
                .toStatus(GrievanceStatus.SUBMITTED)
                .build();
        activityRepository.save(activity);

        // Push real-time notification
        GrievanceSummaryDto summary = toSummaryDto(grievance);
        messagingTemplate.convertAndSend("/topic/grievance-updates", summary);
        messagingTemplate.convertAndSend("/topic/dashboard-stats", dashboardService.getStats());

        log.info("New grievance submitted: {}", grievanceNumber);
        return grievance;
    }

    @Transactional
    public Grievance updateGrievance(Long id, GrievanceUpdateRequest request, String performedBy, String role) {
        Grievance grievance = grievanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grievance not found: " + id));

        GrievanceStatus previousStatus = grievance.getStatus();

        if (request.getStatus() != null) {
            grievance.setStatus(request.getStatus());
            if (request.getStatus() == GrievanceStatus.RESOLVED) {
                grievance.setResolvedAt(LocalDateTime.now());
            } else if (request.getStatus() == GrievanceStatus.CLOSED) {
                grievance.setClosedAt(LocalDateTime.now());
            } else if (request.getStatus() == GrievanceStatus.ACKNOWLEDGED) {
                grievance.setAcknowledgedAt(LocalDateTime.now());
            }
        }

        if (request.getPriority() != null) {
            grievance.setPriority(request.getPriority());
        }

        if (request.getAssignedTo() != null) {
            grievance.setAssignedTo(request.getAssignedTo());
            grievance.setAssignedOfficerName(request.getAssignedOfficerName());
        }

        if (request.getRemarks() != null) {
            grievance.setRemarks(request.getRemarks());
        }

        if (request.getResolutionDetails() != null) {
            grievance.setResolutionDetails(request.getResolutionDetails());
        }

        if (request.isEscalate()) {
            grievance.setEscalated(true);
            grievance.setEscalationCount(grievance.getEscalationCount() + 1);
            grievance.setStatus(GrievanceStatus.ESCALATED);
        }

        grievance = grievanceRepository.save(grievance);

        GrievanceActivity activity = GrievanceActivity.builder()
                .grievance(grievance)
                .action(request.isEscalate() ? "ESCALATED" : "STATUS_UPDATE")
                .performedBy(performedBy)
                .performedByRole(role)
                .notes(request.getRemarks())
                .fromStatus(previousStatus)
                .toStatus(grievance.getStatus())
                .build();
        activityRepository.save(activity);

        GrievanceSummaryDto summary = toSummaryDto(grievance);
        messagingTemplate.convertAndSend("/topic/grievance-updates", summary);
        messagingTemplate.convertAndSend("/topic/dashboard-stats", dashboardService.getStats());

        return grievance;
    }

    public Optional<Grievance> findByGrievanceNumber(String grievanceNumber) {
        return grievanceRepository.findByGrievanceNumber(grievanceNumber);
    }

    public List<Grievance> findAll() {
        return grievanceRepository.findAllOrderBySubmittedAtDesc();
    }

    public List<GrievanceActivity> getActivities(Long grievanceId) {
        return activityRepository.findByGrievanceIdOrderByPerformedAtDesc(grievanceId);
    }

    @Scheduled(fixedRate = 60000) // every minute
    @Transactional
    public void checkSlaBreaches() {
        List<Grievance> candidates = grievanceRepository.findSlaBreachCandidates(LocalDateTime.now());
        for (Grievance g : candidates) {
            g.setSlaBreached(true);
            grievanceRepository.save(g);

            GrievanceActivity activity = GrievanceActivity.builder()
                    .grievance(g)
                    .action("SLA_BREACHED")
                    .performedBy("SYSTEM")
                    .performedByRole("SYSTEM")
                    .notes("SLA deadline exceeded. Grievance requires immediate attention.")
                    .fromStatus(g.getStatus())
                    .toStatus(g.getStatus())
                    .build();
            activityRepository.save(activity);

            messagingTemplate.convertAndSend("/topic/sla-alerts", toSummaryDto(g));
            log.warn("SLA breached for grievance: {}", g.getGrievanceNumber());
        }

        if (!candidates.isEmpty()) {
            messagingTemplate.convertAndSend("/topic/dashboard-stats", dashboardService.getStats());
        }
    }

    @Scheduled(fixedRate = 30000) // every 30 seconds - push live stats
    public void pushLiveStats() {
        try {
            messagingTemplate.convertAndSend("/topic/dashboard-stats", dashboardService.getStats());
        } catch (Exception e) {
            log.error("Error pushing live stats", e);
        }
    }

    private String generateGrievanceNumber(String state, String district) {
        String stateCode = state.substring(0, Math.min(2, state.length())).toUpperCase();
        String distCode = district.substring(0, Math.min(3, district.length())).toUpperCase();
        String year = String.valueOf(LocalDateTime.now().getYear()).substring(2);
        String unique = String.format("%06d", (int) (Math.random() * 999999));
        return String.format("MG-%s%s%s-%s", stateCode, distCode, year, unique);
    }

    public GrievanceSummaryDto toSummaryDto(Grievance g) {
        long daysOpen = ChronoUnit.DAYS.between(g.getSubmittedAt(), LocalDateTime.now());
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
                .description(g.getDescription())
                .submittedAt(g.getSubmittedAt())
                .lastUpdatedAt(g.getLastUpdatedAt())
                .slaDeadline(g.getSlaDeadline())
                .slaBreached(g.isSlaBreached())
                .escalated(g.isEscalated())
                .assignedOfficerName(g.getAssignedOfficerName())
                .daysOpen((int) daysOpen)
                .build();
    }
}
