package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.EnrollmentResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.StudentAuthenticationRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.StudentCourseResponseDTO;
import ar.edu.unnoba.pm2026.courses.model.Student;

import java.util.List;

public interface StudentService {

    void create(Student student) throws Exception;

    String authenticate(StudentAuthenticationRequestDTO dto) throws Exception;

    Student authorize(String token) throws Exception;

    Student findByEmail(String email);

    List<StudentCourseResponseDTO> getAvailableCourses(Student student);

    StudentCourseResponseDTO getCourseDetail(Long courseId, Student student) throws Exception;

    EnrollmentResponseDTO enroll(Long courseId, Student student) throws Exception; //inscribe

    List<EnrollmentResponseDTO> getEnrollments(Student student); //lista de inscripciones
}