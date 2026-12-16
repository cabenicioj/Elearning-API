package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.CreateCourseRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.InstructorEarningsReportDTO;
import ar.edu.unnoba.pm2026.courses.dto.UpdateCourseRequestDTO;
import ar.edu.unnoba.pm2026.courses.model.ApprovalRequest;
import ar.edu.unnoba.pm2026.courses.model.Course;
import ar.edu.unnoba.pm2026.courses.model.Instructor;

import java.util.List;

public interface CourseService {

    List<Course> getCoursesByInstructorId(Long instructorId);

    Course getCourseByIdForInstructor(Instructor instructor, Long courseId);

    Course createCourse(Instructor instructor, CreateCourseRequestDTO dto);

    Course updateCourse(Instructor instructor, Long courseId, UpdateCourseRequestDTO dto);

    void deleteCourse(Instructor instructor, Long courseId);

    //solicitud de aprobacion
    ApprovalRequest submitApprovalRequest(Instructor instructor, Long courseId, String commentInstructor);

    //reporte de ganancias
    List<InstructorEarningsReportDTO> getEarningsReport(Instructor instructor);

}

