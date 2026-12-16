package ar.edu.unnoba.pm2026.courses.dto;


import java.time.LocalDate;

public record EnrollmentReportDTO(Long enrollmentId, LocalDate enrollmentDate, String courseTitle, String studentEmail,
                                  double basePrice, double finalPrice) {

}
