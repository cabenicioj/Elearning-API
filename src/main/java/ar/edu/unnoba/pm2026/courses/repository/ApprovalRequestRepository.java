package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.ApprovalRequest;
import ar.edu.unnoba.pm2026.courses.model.StateAR;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {
    //hereda metodos crud (save, find, delete, etc...)

    List<ApprovalRequest> findByCourseId(Long instructorId);

    List<ApprovalRequest> findByState(StateAR state);

}
