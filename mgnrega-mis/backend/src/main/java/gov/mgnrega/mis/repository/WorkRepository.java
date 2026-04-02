package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.Work;
import gov.mgnrega.mis.model.WorkStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkRepository extends JpaRepository<Work, Long> {

    Optional<Work> findByWorkCode(String workCode);

    List<Work> findByState(String state);

    List<Work> findByStateAndDistrict(String state, String district);

    List<Work> findByStatus(WorkStatus status);

    List<Work> findByStateAndStatus(String state, WorkStatus status);

    @Query("SELECT w.district, COUNT(w), SUM(w.workersEngaged), AVG(w.physicalProgress) " +
           "FROM Work w WHERE w.state = :state GROUP BY w.district")
    List<Object[]> getDistrictWorkSummary(@Param("state") String state);

    @Query("SELECT w.category, COUNT(w) FROM Work w GROUP BY w.category")
    List<Object[]> getCategoryDistribution();

    @Query("SELECT w.state, COUNT(w), SUM(w.workersEngaged), SUM(w.expenditure) " +
           "FROM Work w GROUP BY w.state")
    List<Object[]> getStateWorkSummary();

    @Query("SELECT SUM(w.workersEngaged) FROM Work w WHERE w.status = 'IN_PROGRESS'")
    Long getTotalActiveWorkers();

    long countByStatus(WorkStatus status);
}
