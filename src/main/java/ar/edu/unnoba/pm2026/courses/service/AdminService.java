package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.Administrator;

import java.time.LocalDate;
import java.util.List;

public interface AdminService {

    String authenticate(AdminAuthenticationRequestDTO dto) throws Exception;

    Administrator authorize(String token) throws Exception;

    void create(CreateAdminRequestDTO dto) throws Exception;

    List<AdminResponseDTO> findAll();

    void delete(Long id, Administrator currentAdmin) throws Exception;

    List<ApprovalRequestResponseDTO> getPendingApprovalRequests();

    void resolveApprovalRequest(Long id, ResolveApprovalRequestDTO dto) throws Exception;

    List<AdminCourseSummaryDTO> getPublishedCourses();

    AdminCourseSummaryDTO getCourseDetail(Long id) throws Exception;

    List<CourseEnrolledStudentDTO> getCourseStudents(Long id) throws Exception;

    List<AdminInstructorSummaryDTO> getAllInstructors();

    AdminInstructorSummaryDTO getInstructorDetail(Long id) throws Exception;

    List<AdminCourseSummaryDTO> getInstructorPublishedCourses(Long id) throws Exception;

    List<AdminCourseSummaryDTO> getInstructorPendingCourses(Long id) throws Exception;

    List<AdminStudentSummaryDTO> getAllStudents();

    AdminStudentSummaryDTO getStudentDetail(Long id) throws Exception;

    List<AdminCourseSummaryDTO> getStudentCourses(Long id) throws Exception;

    //ingresos globales
    RevenueReportDTO getGlobalRevenue(LocalDate fromDate, LocalDate toDate) throws Exception;

    //ingresos por cursos
    List<CourseRevenueReportDTO> getCoursesRevenue(LocalDate fromDate, LocalDate toDate) throws Exception;

    List<EnrollmentReportDTO> getEnrollmentsReport(LocalDate fromDate, LocalDate toDate) throws Exception;

}
