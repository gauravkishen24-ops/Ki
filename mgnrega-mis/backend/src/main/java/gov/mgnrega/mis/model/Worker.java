package gov.mgnrega.mis.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "workers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String jobCardNumber;

    @Column(nullable = false)
    private String name;

    private String fatherOrHusbandName;

    private String gender; // MALE, FEMALE, OTHER

    private String category; // SC, ST, OBC, GENERAL

    private LocalDate dateOfBirth;

    // Location
    private String state;
    private String district;
    private String block;
    private String gramPanchayat;
    private String village;

    // Contact
    private String phone;
    private String aadhaarMasked; // last 4 digits only

    // Bank details
    private String bankAccountNumber;
    private String bankName;
    private String ifscCode;
    private String branchName;

    // Employment stats
    @Builder.Default
    private Integer totalDaysWorked = 0;
    @Builder.Default
    private Double totalWagesEarned = 0.0;

    @Builder.Default
    private Boolean active = true;

    private LocalDate registrationDate;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
