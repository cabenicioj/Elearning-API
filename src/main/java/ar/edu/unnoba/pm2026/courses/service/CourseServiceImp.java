package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.CreateCourseRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorEarningsReportDTO;
import ar.edu.unnoba.pm2026.courses.dto.UpdateCourseRequestDTO;
import ar.edu.unnoba.pm2026.courses.model.*;
import ar.edu.unnoba.pm2026.courses.repository.ApprovalRequestRepository;
import ar.edu.unnoba.pm2026.courses.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service //pertenece a la capa de logica
public class CourseServiceImp implements CourseService {

    private final CourseRepository courseRepository;
    private final ApprovalRequestRepository appReqRepository;

    @Autowired //opcional cuando hay un solo constructor
    public CourseServiceImp(CourseRepository courseRepository, ApprovalRequestRepository appReqRepository) {
        this.courseRepository = courseRepository;
        this.appReqRepository = appReqRepository;
    }

    @Override
    public List<Course> getCoursesByInstructorId(Long instructorId){
      return courseRepository.findByInstructorId(instructorId);
    }

    @Override
    public Course getCourseByIdForInstructor(Instructor instructor, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Curso no encontrado"));
        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new RuntimeException("No tenés permiso para acceder a este curso");
        }
        return course;
    }

    @Override
    public Course createCourse(Instructor instructor, CreateCourseRequestDTO dto) {

        validateCourseData(instructor, dto.speciality(), dto.quota(), dto.basePrice(), dto.firstDate(), dto.lastDate());

        Course course = new Course();
        course.setTitle(dto.title());
        course.setDescription(dto.description());
        course.setSpeciality(dto.speciality());
        course.setQuota(dto.quota());
        course.setBasePrice(dto.basePrice());
        course.setFirstDate(dto.firstDate());
        course.setLastDate(dto.lastDate());
        course.setInstructor(instructor);
        course.setStateCourse(StateCourse.DRAFT);

        return courseRepository.save(course);
    }

    @Override
    public Course updateCourse(Instructor instructor, Long courseId, UpdateCourseRequestDTO dto) {
        Course course = getCourseByIdForInstructor(instructor, courseId);
        if (course.getStateCourse() != StateCourse.DRAFT) {
            throw new RuntimeException("Solo se pueden editar cursos en estado DRAFT");
        }

        validateCourseData(instructor, dto.speciality(), dto.quota(), dto.basePrice(), dto.firstDate(), dto.lastDate());

        course.setTitle(dto.title());
        course.setDescription(dto.description());
        course.setSpeciality(dto.speciality());
        course.setQuota(dto.quota());
        course.setBasePrice(dto.basePrice());
        course.setFirstDate(dto.firstDate());
        course.setLastDate(dto.lastDate());

        return courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Instructor instructor, Long courseId) {
        Course course = getCourseByIdForInstructor(instructor, courseId);
        if (course.getStateCourse() != StateCourse.DRAFT) {
            throw new RuntimeException("Solo se pueden eliminar cursos en estado DRAFT");
        }
        courseRepository.delete(course);
    }

    @Override
    //solicitud de aprobacion
    public ApprovalRequest submitApprovalRequest(Instructor instructor, Long courseId, String commentInstructor) {
        Course course = getCourseByIdForInstructor(instructor, courseId);
        if (course.getStateCourse() != StateCourse.DRAFT) {
            throw new RuntimeException("Solo se pueden enviar a aprobación cursos en estado DRAFT");
        }

        course.setStateCourse(StateCourse.PENDING_APPROVAL);
        courseRepository.save(course);

        ApprovalRequest request = new ApprovalRequest();
        request.setCourse(course);
        request.setRequestDate(new Date());
        request.setCommentInstructor(commentInstructor);
        request.setState(StateAR.SUBMITTED);

        return appReqRepository.save(request);
    }

    @Override
    //reporte de ganancias
    public List<InstructorEarningsReportDTO> getEarningsReport(Instructor instructor) {
        List<Course> courses = courseRepository.findByInstructorId(instructor.getId());

        return courses.stream().map(course -> {
            int enrolledCount = course.getEnrollments() != null ? course.getEnrollments().size() : 0;
            double totalRevenue = course.getEnrollments() != null
                    ? course.getEnrollments().stream().mapToDouble(Enrollment::getFinalPrice).sum() : 0.0;
            double instructorEarnings = totalRevenue * 0.65;

            return new InstructorEarningsReportDTO(course.getId(), course.getTitle(), enrolledCount, totalRevenue,
                    instructorEarnings);}).toList();
    }

    //metodo auxiliar p validar datos de un curso
    private void validateCourseData(Instructor instructor, Speciality speciality, int quota, double basePrice,
                                    LocalDate firstDate, LocalDate lastDate){
        if (instructor.getSpecialities() == null || !instructor.getSpecialities().contains(speciality)) {
            throw new RuntimeException("El instructor no posee la especialidad seleccionada");
        }
        if (quota <= 0) {
            throw new RuntimeException("El cupo debe ser mayor a 0");
        }
        if (basePrice < 0) {
            throw new RuntimeException("El precio base no puede ser negativo");
        }
        if (firstDate == null || lastDate == null || !firstDate.isBefore(lastDate)) {
            throw new RuntimeException("La fecha de inicio debe ser anterior a la fecha de fin");
        }
    }
}
