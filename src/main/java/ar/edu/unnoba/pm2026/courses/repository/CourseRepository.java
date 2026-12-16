package ar.edu.unnoba.pm2026.courses.repository;

import ar.edu.unnoba.pm2026.courses.model.Course;
import ar.edu.unnoba.pm2026.courses.model.StateCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository //integrara la capa de datos para luego integrarlo a la capa service
public interface CourseRepository extends JpaRepository<Course, Long> {
    //hereda metodos crud (save, find, delete, etc...)

    List<Course> findByInstructorId(Long InstructorId);

    List<Course> findByInstructorIdAndStateCourse(Long InstructorId, StateCourse stateCourse);

    List<Course> findByStateCourseOrderByFirstDate(StateCourse stateCourse);

}