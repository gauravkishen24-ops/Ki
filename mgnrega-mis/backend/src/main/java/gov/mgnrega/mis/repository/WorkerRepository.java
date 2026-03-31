package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.Worker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {

    Optional<Worker> findByJobCardNumber(String jobCardNumber);

    List<Worker> findByState(String state);

    List<Worker> findByStateAndDistrict(String state, String district);

    @Query("SELECT w.state, COUNT(w) FROM Worker w WHERE w.active = true GROUP BY w.state")
    List<Object[]> getWorkerCountByState();

    @Query("SELECT w.gender, COUNT(w) FROM Worker w WHERE w.state = :state GROUP BY w.gender")
    List<Object[]> getGenderDistributionByState(@Param("state") String state);

    long countByStateAndActive(String state, Boolean active);

    long countByActive(Boolean active);
}
