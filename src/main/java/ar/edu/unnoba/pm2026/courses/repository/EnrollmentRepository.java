package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.time.LocalDate;
import java.util.List;

@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    //hereda metodos crud (save, find, delete, etc...)

    List<Enrollment> findByCourseId(Long courseId);

    long countByCourseId(Long courseId);

    List<Enrollment> findByStudentIdOrderByDateMade(Long studentId);

    List<Enrollment> findByStudentIdOrderByDateMadeDesc(Long studentId);

    List<Enrollment> findByDateMadeBetween(LocalDate start, LocalDate end);

    List<Enrollment> findByCourseInstructorId(Long instructorId);

    List<Enrollment> findByCourseInstructorIdAndDateMadeBetween(Long instructorId, LocalDate fromDate, LocalDate toDate);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
