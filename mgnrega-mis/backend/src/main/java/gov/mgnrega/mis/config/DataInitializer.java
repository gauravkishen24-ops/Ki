package gov.mgnrega.mis.config;

import gov.mgnrega.mis.model.*;
import gov.mgnrega.mis.repository.GrievanceRepository;
import gov.mgnrega.mis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final GrievanceRepository grievanceRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42);

    @Override
    public void run(String... args) {
        seedUsers();
        seedGrievances();
        log.info("Data initialization complete.");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        List<User> users = Arrays.asList(
            createUser("admin", "Admin@123", "System Administrator", "admin@mgnrega.gov.in", UserRole.ADMIN, "Rajasthan", "Jaipur", "Central"),
            createUser("state_raj", "State@123", "State Officer Rajasthan", "state.raj@mgnrega.gov.in", UserRole.STATE_OFFICER, "Rajasthan", "Jaipur", "HQ"),
            createUser("dist_jaipur", "Dist@123", "District Officer Jaipur", "dist.jaipur@mgnrega.gov.in", UserRole.DISTRICT_OFFICER, "Rajasthan", "Jaipur", "Block A"),
            createUser("dist_jodhpur", "Dist@123", "District Officer Jodhpur", "dist.jodhpur@mgnrega.gov.in", UserRole.DISTRICT_OFFICER, "Rajasthan", "Jodhpur", "Block B"),
            createUser("field_jaipur", "Field@123", "Field Officer Jaipur", "field.jaipur@mgnrega.gov.in", UserRole.FIELD_OFFICER, "Rajasthan", "Jaipur", "Sanganer"),
            createUser("field_jodhpur", "Field@123", "Field Officer Jodhpur", "field.jodhpur@mgnrega.gov.in", UserRole.FIELD_OFFICER, "Rajasthan", "Jodhpur", "Mandore"),
            createUser("block_sanganer", "Block@123", "Block Officer Sanganer", "block.sanganer@mgnrega.gov.in", UserRole.BLOCK_OFFICER, "Rajasthan", "Jaipur", "Sanganer"),
            createUser("citizen1", "Citizen@123", "Ramesh Kumar", "ramesh@gmail.com", UserRole.CITIZEN, "Rajasthan", "Jaipur", "Sanganer")
        );

        userRepository.saveAll(users);
        log.info("Seeded {} users", users.size());
    }

    private User createUser(String username, String password, String fullName, String email,
                             UserRole role, String state, String district, String block) {
        return User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .email(email)
                .role(role)
                .state(state)
                .district(district)
                .block(block)
                .active(true)
                .build();
    }

    private void seedGrievances() {
        if (grievanceRepository.count() > 0) return;

        String[] states = {"Rajasthan", "Uttar Pradesh", "Madhya Pradesh", "Bihar", "Jharkhand"};
        String[][] districts = {
            {"Jaipur", "Jodhpur", "Udaipur", "Alwar", "Barmer"},
            {"Lucknow", "Varanasi", "Allahabad", "Agra", "Kanpur"},
            {"Bhopal", "Indore", "Jabalpur", "Gwalior", "Rewa"},
            {"Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Araria"},
            {"Ranchi", "Dhanbad", "Bokaro", "Hazaribagh", "Palamu"}
        };
        String[] blocks = {"Block A", "Block B", "Block C", "Block D"};
        String[] gps = {"Gram Panchayat 1", "Gram Panchayat 2", "Gram Panchayat 3"};

        String[] schemeCategories = {
            "JOB_CARD_ISSUE", "WAGE_PAYMENT_DELAY", "UNEMPLOYMENT_ALLOWANCE",
            "DISCRIMINATION", "BANK_ACCOUNT_ISSUE", "ENROLLMENT_ISSUE", "MATERNITY_BENEFIT"
        };
        String[] workCategories = {
            "WORK_ALLOCATION", "WORK_SITE_CONDITIONS", "MEASUREMENT_DISPUTE",
            "MUSTER_ROLL_DISCREPANCY", "ATTENDANCE_MARKING", "MATERIAL_PROCUREMENT",
            "SAFETY_VIOLATION", "CONTRACTOR_MISCONDUCT"
        };

        String[] schemeDescriptions = {
            "Job card not issued despite applying 3 months ago at Gram Panchayat office",
            "Wages for 15 days work not received for the month of January 2026",
            "Applied for unemployment allowance 45 days ago, no response received",
            "Being discriminated against in work allocation based on caste",
            "Bank account linked to wrong AADHAAR number, wages not credited",
            "Name not appearing in job card despite enrollment application",
            "Maternity benefit of Rs 6000 not received after delivery in November 2025"
        };
        String[] workDescriptions = {
            "Work not allocated despite 15 days demand application submission",
            "Work site has no shade, water or first-aid kit, posing health risks",
            "Measurement of completed earthwork recorded less than actual work done",
            "Muster roll shows attendance for days worker was absent, wages misappropriated",
            "Attendance not marked for 3 days despite being present at work site",
            "Substandard material procured for road construction, work quality is poor",
            "No safety measures at construction site, worker got injured last week",
            "Contractor forcing workers to work beyond 8 hours without overtime pay"
        };

        String[] names = {"Ramesh Kumar", "Sita Devi", "Mahesh Yadav", "Pushpa Kumari",
                "Rajesh Singh", "Meena Devi", "Suresh Patel", "Kamla Bai",
                "Vikram Sharma", "Anita Verma", "Raju Meena", "Geeta Kumari"};

        Priority[] priorities = {Priority.LOW, Priority.MEDIUM, Priority.HIGH, Priority.CRITICAL};
        GrievanceStatus[] statuses = {
            GrievanceStatus.SUBMITTED, GrievanceStatus.ACKNOWLEDGED,
            GrievanceStatus.UNDER_INVESTIGATION, GrievanceStatus.PENDING_ACTION,
            GrievanceStatus.RESOLVED, GrievanceStatus.ESCALATED, GrievanceStatus.CLOSED
        };

        for (int i = 0; i < 120; i++) {
            int stateIdx = random.nextInt(states.length);
            int distIdx = random.nextInt(districts[stateIdx].length);
            String state = states[stateIdx];
            String district = districts[stateIdx][distIdx];

            boolean isScheme = random.nextBoolean();
            String[] categories = isScheme ? schemeCategories : workCategories;
            String[] descriptions = isScheme ? schemeDescriptions : workDescriptions;
            String type = isScheme ? "SCHEME_RELATED" : "WORK_RELATED";
            String categoryName = categories[random.nextInt(categories.length)];

            Priority priority = priorities[random.nextInt(priorities.length)];
            GrievanceStatus status = statuses[random.nextInt(statuses.length)];
            String name = names[random.nextInt(names.length)];

            LocalDateTime submittedAt = LocalDateTime.now().minusDays(random.nextInt(90));

            String stateCode = state.substring(0, 2).toUpperCase();
            String distCode = district.substring(0, Math.min(3, district.length())).toUpperCase();
            String grievanceNumber = String.format("MG-%s%s26-%06d", stateCode, distCode, i + 1001);

            Grievance g = Grievance.builder()
                    .grievanceNumber(grievanceNumber)
                    .complainantName(name)
                    .complainantPhone("9" + String.format("%09d", random.nextInt(900000000)))
                    .jobCardNumber("JC-" + state.substring(0, 2).toUpperCase() + "-" + String.format("%08d", random.nextInt(99999999)))
                    .state(state)
                    .district(district)
                    .block(blocks[random.nextInt(blocks.length)])
                    .gramPanchayat(gps[random.nextInt(gps.length)])
                    .category(GrievanceCategory.valueOf(categoryName))
                    .grievanceType(type)
                    .description(descriptions[random.nextInt(descriptions.length)])
                    .priority(priority)
                    .status(status)
                    .financialYear("2025-26")
                    .escalated(status == GrievanceStatus.ESCALATED || (random.nextInt(10) < 2))
                    .escalationCount(status == GrievanceStatus.ESCALATED ? 1 : 0)
                    .slaBreached(random.nextInt(10) < 3)
                    .submittedAt(submittedAt)
                    .lastUpdatedAt(submittedAt.plusDays(random.nextInt(5)))
                    .slaDeadline(priority == Priority.CRITICAL ? submittedAt.plusDays(7) : submittedAt.plusDays(30))
                    .build();

            if (status == GrievanceStatus.RESOLVED || status == GrievanceStatus.CLOSED) {
                g.setResolvedAt(submittedAt.plusDays(random.nextInt(25) + 1));
                g.setResolutionDetails("Issue resolved after investigation. Action taken against concerned officials.");
            }
            if (status == GrievanceStatus.ACKNOWLEDGED) {
                g.setAcknowledgedAt(submittedAt.plusDays(1));
            }
            if (status != GrievanceStatus.SUBMITTED) {
                g.setAssignedTo("field_officer_" + distIdx);
                g.setAssignedOfficerName("Field Officer - " + district);
            }

            grievanceRepository.save(g);
        }

        log.info("Seeded 120 sample grievances");
    }
}
