package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.Grievance;
import gov.mgnrega.mis.model.GrievanceCategory;
import gov.mgnrega.mis.model.GrievanceStatus;
import gov.mgnrega.mis.model.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {

    Optional<Grievance> findByGrievanceNumber(String grievanceNumber);

    List<Grievance> findByStatus(GrievanceStatus status);

    List<Grievance> findByStateAndDistrict(String state, String district);

    List<Grievance> findByDistrict(String district);

    List<Grievance> findByAssignedTo(String assignedTo);

    List<Grievance> findByGrievanceType(String grievanceType);

    List<Grievance> findByPriority(Priority priority);

    List<Grievance> findBySlaBreachedTrue();

    List<Grievance> findByEscalatedTrue();

    List<Grievance> findBySubmittedAtBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COUNT(g) FROM Grievance g WHERE g.status = :status")
    Long countByStatus(@Param("status") GrievanceStatus status);

    @Query("SELECT COUNT(g) FROM Grievance g WHERE g.grievanceType = :type")
    Long countByGrievanceType(@Param("type") String type);

    @Query("SELECT COUNT(g) FROM Grievance g WHERE g.slaBreached = true")
    Long countSlaBreached();

    @Query("SELECT COUNT(g) FROM Grievance g WHERE g.escalated = true")
    Long countEscalated();

    @Query("SELECT g.category, COUNT(g) FROM Grievance g GROUP BY g.category")
    List<Object[]> countByCategory();

    @Query("SELECT g.district, COUNT(g) FROM Grievance g GROUP BY g.district ORDER BY COUNT(g) DESC")
    List<Object[]> countByDistrict();

    @Query("SELECT g.state, COUNT(g) FROM Grievance g GROUP BY g.state")
    List<Object[]> countByState();

    @Query("SELECT g.status, COUNT(g) FROM Grievance g GROUP BY g.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT g.priority, COUNT(g) FROM Grievance g GROUP BY g.priority")
    List<Object[]> countByPriority();

    @Query("SELECT g FROM Grievance g WHERE g.submittedAt >= :since ORDER BY g.submittedAt DESC")
    List<Grievance> findRecentGrievances(@Param("since") LocalDateTime since);

    @Query("SELECT g FROM Grievance g WHERE g.slaDeadline < :now AND g.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND g.slaBreached = false")
    List<Grievance> findSlaBreachCandidates(@Param("now") LocalDateTime now);

    @Query("SELECT AVG(DATEDIFF(g.resolvedAt, g.submittedAt)) FROM Grievance g WHERE g.resolvedAt IS NOT NULL")
    Double avgResolutionDays();

    @Query("SELECT g FROM Grievance g ORDER BY g.submittedAt DESC")
    List<Grievance> findAllOrderBySubmittedAtDesc();

    @Query("SELECT COUNT(g) FROM Grievance g WHERE g.submittedAt >= :from AND g.submittedAt < :to")
    Long countByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
