package gov.mgnrega.mis.config;

import gov.mgnrega.mis.model.*;
import gov.mgnrega.mis.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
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
    private final WorkRepository workRepository;
    private final WorkerRepository workerRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random(42);

    @Override
    public void run(String... args) {
        seedUsers();
        seedGrievances();
        seedWorkers();
        seedWorks();
        seedPayments();
        log.info("Data initialization complete.");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        List<User> users = Arrays.asList(
            createUser("admin", "Admin@123", "System Administrator", "admin@mgnrega.gov.in", UserRole.ADMIN, "Rajasthan", "Jaipur", "Central"),
            createUser("state_raj", "State@123", "State Officer Rajasthan", "state.raj@mgnrega.gov.in", UserRole.STATE_OFFICER, "Rajasthan", "Jaipur", "HQ"),
            createUser("state_up", "State@123", "State Officer UP", "state.up@mgnrega.gov.in", UserRole.STATE_OFFICER, "Uttar Pradesh", "Lucknow", "HQ"),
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

    private void seedWorkers() {
        if (workerRepository.count() > 0) return;

        String[] states = {"Rajasthan", "Uttar Pradesh", "Madhya Pradesh", "Bihar", "Jharkhand"};
        String[][] districts = {
            {"Jaipur", "Jodhpur", "Udaipur", "Alwar", "Barmer"},
            {"Lucknow", "Varanasi", "Allahabad", "Agra", "Kanpur"},
            {"Bhopal", "Indore", "Jabalpur", "Gwalior", "Rewa"},
            {"Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Araria"},
            {"Ranchi", "Dhanbad", "Bokaro", "Hazaribagh", "Palamu"}
        };
        String[] blocks = {"Block A", "Block B", "Block C", "Block D"};
        String[] gps = {"GP Rampur", "GP Shivpur", "GP Laxmipur", "GP Krishnapur", "GP Anandpur"};
        String[] villages = {"Mohalla East", "Mohalla West", "Main Village", "New Colony"};
        String[] maleNames = {"Ramesh Kumar", "Suresh Patel", "Mahesh Yadav", "Rajesh Singh",
                "Vikram Sharma", "Dinesh Meena", "Ganesh Sahu", "Naresh Rawat"};
        String[] femaleNames = {"Sita Devi", "Pushpa Kumari", "Meena Devi", "Kamla Bai",
                "Anita Verma", "Geeta Kumari", "Savita Singh", "Rekha Patel"};
        String[] categories = {"SC", "ST", "OBC", "GENERAL"};
        String[] banks = {"State Bank of India", "Bank of Baroda", "Punjab National Bank",
                "Canara Bank", "Union Bank of India", "Indian Bank"};

        for (int i = 0; i < 200; i++) {
            int stateIdx = random.nextInt(states.length);
            int distIdx = random.nextInt(districts[stateIdx].length);
            String state = states[stateIdx];
            String district = districts[stateIdx][distIdx];
            boolean isFemale = random.nextBoolean();
            String name = isFemale ? femaleNames[random.nextInt(femaleNames.length)]
                                   : maleNames[random.nextInt(maleNames.length)];
            String stCode = state.substring(0, 2).toUpperCase();
            String dtCode = district.substring(0, Math.min(3, district.length())).toUpperCase();
            String jobCard = String.format("JC-%s-%s-%04d-%06d", stCode, dtCode,
                    LocalDate.now().getYear() % 100, i + 1001);

            int daysWorked = random.nextInt(100) + 20;
            double wageRate = 200 + random.nextInt(100);

            workerRepository.save(Worker.builder()
                    .jobCardNumber(jobCard)
                    .name(name)
                    .fatherOrHusbandName(maleNames[random.nextInt(maleNames.length)])
                    .gender(isFemale ? "FEMALE" : "MALE")
                    .category(categories[random.nextInt(categories.length)])
                    .dateOfBirth(LocalDate.now().minusYears(25 + random.nextInt(30)))
                    .state(state)
                    .district(district)
                    .block(blocks[random.nextInt(blocks.length)])
                    .gramPanchayat(gps[random.nextInt(gps.length)])
                    .village(villages[random.nextInt(villages.length)])
                    .phone("9" + String.format("%09d", random.nextInt(900000000)))
                    .aadhaarMasked("XXXX-XXXX-" + String.format("%04d", random.nextInt(9999)))
                    .bankAccountNumber(String.format("%016d", (long)(random.nextDouble() * 9999999999999999L)))
                    .bankName(banks[random.nextInt(banks.length)])
                    .ifscCode("SBIN00" + String.format("%05d", random.nextInt(99999)))
                    .totalDaysWorked(daysWorked)
                    .totalWagesEarned(daysWorked * wageRate)
                    .active(true)
                    .registrationDate(LocalDate.now().minusDays(random.nextInt(365) + 90))
                    .build());
        }
        log.info("Seeded 200 sample workers");
    }

    private void seedWorks() {
        if (workRepository.count() > 0) return;

        String[] states = {"Rajasthan", "Uttar Pradesh", "Madhya Pradesh", "Bihar", "Jharkhand"};
        String[][] districts = {
            {"Jaipur", "Jodhpur", "Udaipur", "Alwar", "Barmer"},
            {"Lucknow", "Varanasi", "Allahabad", "Agra", "Kanpur"},
            {"Bhopal", "Indore", "Jabalpur", "Gwalior", "Rewa"},
            {"Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Araria"},
            {"Ranchi", "Dhanbad", "Bokaro", "Hazaribagh", "Palamu"}
        };
        String[] blocks = {"Block A", "Block B", "Block C", "Block D"};
        String[] gps = {"GP Rampur", "GP Shivpur", "GP Laxmipur", "GP Krishnapur", "GP Anandpur"};
        WorkCategory[] categories = WorkCategory.values();
        WorkStatus[] statuses = {WorkStatus.SANCTIONED, WorkStatus.IN_PROGRESS, WorkStatus.IN_PROGRESS,
                WorkStatus.IN_PROGRESS, WorkStatus.COMPLETED, WorkStatus.COMPLETED, WorkStatus.SUSPENDED};

        String[][] workNameTemplates = {
            {"Strengthening of Village Road - ", "Construction of CC Road at ", "Formation Cutting of Road to "},
            {"Deepening of Village Pond at ", "Construction of New Pond at ", "Renovation of Old Pond - "},
            {"Construction of Open Well at ", "Deepening of Existing Well - ", "New Borewell at "},
            {"Drain Construction - ", "Storm Water Drain at ", "Drainage Improvement Work "},
            {"Plantation Drive at ", "Fruit Tree Plantation - ", "Afforestation Work "},
            {"Land Levelling Work at ", "Land Development at ", "Bunding Work - "},
            {"Soil Conservation Work - ", "Contour Bunding at ", "Stone Pitching at "},
            {"Flood Protection Embankment at ", "River Bank Protection - ", "Nala Bunding Work "},
            {"Village Connectivity Road - ", "Link Road to ", "Rural Road Construction "},
            {"Check Dam Construction at ", "Water Harvesting Structure - ", "Nala Deepening Work "},
            {"Community Hall Construction at ", "Anganwadi Building at ", "Gram Sabha Bhawan "},
            {"Watershed Development Work - ", "Catchment Area Treatment at ", "Gully Plugging Work "}
        };

        String[] officers = {"Er. Ramesh Kumar", "Er. Suresh Patel", "Er. Mahesh Singh",
                "Er. Dinesh Sharma", "Er. Rajesh Yadav", "Er. Vikram Meena"};

        for (int i = 0; i < 150; i++) {
            int stateIdx = random.nextInt(states.length);
            int distIdx = random.nextInt(districts[stateIdx].length);
            String state = states[stateIdx];
            String district = districts[stateIdx][distIdx];
            String block = blocks[random.nextInt(blocks.length)];
            String gp = gps[random.nextInt(gps.length)];

            WorkCategory category = categories[random.nextInt(categories.length)];
            WorkStatus status = statuses[random.nextInt(statuses.length)];

            int catIdx = category.ordinal() % workNameTemplates.length;
            String workNamePrefix = workNameTemplates[catIdx][random.nextInt(3)];
            String workName = workNamePrefix + gp;

            String stCode = state.substring(0, 2).toUpperCase();
            String dtCode = district.substring(0, Math.min(3, district.length())).toUpperCase();
            String workCode = String.format("WK-%s-%s-2526-%05d", stCode, dtCode, i + 1001);

            double estimatedCost = 200000 + random.nextInt(4800000);
            double progressPct = status == WorkStatus.COMPLETED ? 100.0
                    : status == WorkStatus.IN_PROGRESS ? 20 + random.nextInt(75)
                    : status == WorkStatus.SANCTIONED ? 0.0
                    : 10 + random.nextInt(40);
            double expenditure = estimatedCost * progressPct / 100 * (0.8 + random.nextDouble() * 0.25);
            double finProgress = estimatedCost > 0 ? expenditure / estimatedCost * 100 : 0;

            int sanctionedManDays = 500 + random.nextInt(2000);
            int completedManDays = (int)(sanctionedManDays * progressPct / 100);
            int workers = 10 + random.nextInt(50);
            int women = (int)(workers * (0.35 + random.nextDouble() * 0.25));
            int sc = (int)(workers * random.nextDouble() * 0.20);
            int st = (int)(workers * random.nextDouble() * 0.15);

            LocalDate sanctionDate = LocalDate.now().minusDays(random.nextInt(180) + 30);
            LocalDate startDate = (status != WorkStatus.SANCTIONED)
                    ? sanctionDate.plusDays(random.nextInt(30))
                    : null;
            LocalDate expectedEnd = sanctionDate.plusDays(120 + random.nextInt(120));
            LocalDate actualEnd = (status == WorkStatus.COMPLETED) ? expectedEnd.minusDays(random.nextInt(30)) : null;

            workRepository.save(Work.builder()
                    .workCode(workCode)
                    .workName(workName)
                    .category(category)
                    .status(status)
                    .state(state)
                    .district(district)
                    .block(block)
                    .gramPanchayat(gp)
                    .estimatedCost(estimatedCost)
                    .expenditure(status != WorkStatus.SANCTIONED ? expenditure : 0)
                    .financialYear("2025-26")
                    .sanctionedManDays(sanctionedManDays)
                    .completedManDays(completedManDays)
                    .workersEngaged(status == WorkStatus.IN_PROGRESS ? workers : 0)
                    .womenWorkers(status == WorkStatus.IN_PROGRESS ? women : 0)
                    .scWorkers(status == WorkStatus.IN_PROGRESS ? sc : 0)
                    .stWorkers(status == WorkStatus.IN_PROGRESS ? st : 0)
                    .physicalProgress(Math.min(100.0, progressPct))
                    .financialProgress(Math.min(100.0, finProgress))
                    .sanctionDate(sanctionDate)
                    .startDate(startDate)
                    .expectedCompletionDate(expectedEnd)
                    .actualCompletionDate(actualEnd)
                    .officerInCharge(officers[random.nextInt(officers.length)])
                    .build());
        }
        log.info("Seeded 150 sample works");
    }

    private void seedPayments() {
        if (paymentRepository.count() > 0) return;

        List<Worker> workers = workerRepository.findAll();
        if (workers.isEmpty()) return;

        String[] states = {"Rajasthan", "Uttar Pradesh", "Madhya Pradesh", "Bihar", "Jharkhand"};
        String[][] districts = {
            {"Jaipur", "Jodhpur", "Udaipur", "Alwar", "Barmer"},
            {"Lucknow", "Varanasi", "Allahabad", "Agra", "Kanpur"},
            {"Bhopal", "Indore", "Jabalpur", "Gwalior", "Rewa"},
            {"Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Araria"},
            {"Ranchi", "Dhanbad", "Bokaro", "Hazaribagh", "Palamu"}
        };

        PaymentStatus[] statuses = {
            PaymentStatus.PENDING, PaymentStatus.FTO_GENERATED, PaymentStatus.PROCESSED,
            PaymentStatus.CREDITED, PaymentStatus.CREDITED, PaymentStatus.CREDITED,
            PaymentStatus.FAILED
        };

        for (int i = 0; i < 300; i++) {
            Worker worker = workers.get(random.nextInt(workers.size()));
            int stateIdx = random.nextInt(states.length);
            int distIdx = random.nextInt(districts[stateIdx].length);
            String state = states[stateIdx];

            int daysWorked = 5 + random.nextInt(20);
            double wageRate = 200 + random.nextInt(100);
            double amount = daysWorked * wageRate;
            PaymentStatus status = statuses[random.nextInt(statuses.length)];

            LocalDate fromDate = LocalDate.now().minusDays(random.nextInt(90) + 15);
            LocalDate toDate = fromDate.plusDays(daysWorked);

            String ftoNum = String.format("FTO-%s-%05d", state.substring(0, 2).toUpperCase(), i + 2001);

            Payment p = Payment.builder()
                    .ftoNumber(ftoNum)
                    .worker(worker)
                    .fromDate(fromDate)
                    .toDate(toDate)
                    .daysWorked(daysWorked)
                    .amount(amount)
                    .status(status)
                    .state(state)
                    .district(districts[stateIdx][distIdx])
                    .financialYear("2025-26")
                    .build();

            if (status == PaymentStatus.CREDITED) {
                p.setProcessedDate(toDate.plusDays(5 + random.nextInt(10)));
                p.setTransactionId("TXN" + String.format("%012d", (long)(random.nextDouble() * 999999999999L)));
            }
            if (status == PaymentStatus.FAILED || status == PaymentStatus.REJECTED) {
                p.setRejectionReason("Invalid bank account details");
            }

            paymentRepository.save(p);
        }
        log.info("Seeded 300 sample payments");
    }
}
