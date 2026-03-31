package gov.mgnrega.mis.repository;

import gov.mgnrega.mis.model.Payment;
import gov.mgnrega.mis.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByState(String state);

    List<Payment> findByStateAndStatus(String state, PaymentStatus status);

    List<Payment> findByStatus(PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'CREDITED'")
    Double getTotalDisbursed();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'CREDITED' AND p.state = :state")
    Double getTotalDisbursedByState(@Param("state") String state);

    @Query("SELECT p.state, SUM(p.amount), COUNT(p) FROM Payment p WHERE p.status = 'CREDITED' GROUP BY p.state")
    List<Object[]> getDisbursementByState();

    long countByStatus(PaymentStatus status);

    long countByStateAndStatus(String state, PaymentStatus status);
}
