package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.Attendance;
import gov.mgnrega.mis.model.Work;
import gov.mgnrega.mis.model.Worker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByWork(Work work);

    List<Attendance> findByWorker(Worker worker);

    List<Attendance> findByAttendanceDateBetween(LocalDate from, LocalDate to);

    @Query("SELECT SUM(a.daysPresent) FROM Attendance a WHERE a.worker.id = :workerId")
    Double getTotalDaysByWorker(@Param("workerId") Long workerId);

    @Query("SELECT SUM(a.wagesEarned) FROM Attendance a WHERE a.worker.id = :workerId")
    Double getTotalWagesByWorker(@Param("workerId") Long workerId);

    @Query("SELECT a.attendanceDate, COUNT(a), SUM(a.wagesEarned) " +
           "FROM Attendance a WHERE a.attendanceDate >= :from GROUP BY a.attendanceDate ORDER BY a.attendanceDate")
    List<Object[]> getDailyAttendanceSummary(@Param("from") LocalDate from);
}
