package gov.mgnrega.mis.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "works")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String workCode;

    @Column(nullable = false)
    private String workName;

    @Enumerated(EnumType.STRING)
    private WorkCategory category;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private WorkStatus status = WorkStatus.SANCTIONED;

    // Location hierarchy
    private String state;
    private String district;
    private String block;
    private String gramPanchayat;

    // Financial details
    private Double estimatedCost;
    private Double expenditure;
    private String financialYear;

    // Employment details
    @Builder.Default
    private Integer sanctionedManDays = 0;
    @Builder.Default
    private Integer completedManDays = 0;
    @Builder.Default
    private Integer workersEngaged = 0;
    @Builder.Default
    private Integer scWorkers = 0;
    @Builder.Default
    private Integer stWorkers = 0;
    @Builder.Default
    private Integer womenWorkers = 0;

    // Progress
    @Builder.Default
    private Double physicalProgress = 0.0;   // percentage 0-100
    @Builder.Default
    private Double financialProgress = 0.0;  // percentage 0-100

    // Timeline
    private LocalDate sanctionDate;
    private LocalDate startDate;
    private LocalDate expectedCompletionDate;
    private LocalDate actualCompletionDate;

    // Officer
    private String officerInCharge;
    private String officerContact;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
