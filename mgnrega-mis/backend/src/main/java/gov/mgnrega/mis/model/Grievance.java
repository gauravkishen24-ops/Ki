package gov.mgnrega.mis.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grievances")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Grievance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String grievanceNumber;

    @NotBlank
    private String complainantName;

    private String complainantPhone;
    private String complainantEmail;

    @Column(nullable = false)
    private String jobCardNumber;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String block;

    private String gramPanchayat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GrievanceCategory category;

    @Column(nullable = false)
    private String grievanceType; // "SCHEME_RELATED" or "WORK_RELATED"

    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String expectedResolution;

    @Enumerated(EnumType.STRING)
    private GrievanceStatus status;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private String assignedTo;
    private String assignedOfficerName;
    private String assignedDistrict;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(columnDefinition = "TEXT")
    private String resolutionDetails;

    private LocalDateTime submittedAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime slaDeadline;

    private boolean slaBreached;
    private boolean escalated;
    private int escalationCount;

    private String workId;
    private String financialYear;
    private Double amountInvolved;

    @OneToMany(mappedBy = "grievance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GrievanceActivity> activities = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
        lastUpdatedAt = LocalDateTime.now();
        status = GrievanceStatus.SUBMITTED;
        slaBreached = false;
        escalated = false;
        escalationCount = 0;
        // SLA: 30 days for normal, 7 days for critical
        slaDeadline = priority == Priority.CRITICAL
                ? submittedAt.plusDays(7)
                : submittedAt.plusDays(30);
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdatedAt = LocalDateTime.now();
    }
}
