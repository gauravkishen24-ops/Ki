package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.GrievanceActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrievanceActivityRepository extends JpaRepository<GrievanceActivity, Long> {
    List<GrievanceActivity> findByGrievanceIdOrderByPerformedAtDesc(Long grievanceId);
}
