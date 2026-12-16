package ar.edu.unnoba.pm2026.courses.dto;


import java.time.LocalDate;

public record EnrollmentResponseDTO(Long id, LocalDate dateMade, Long courseId, String courseTitle, double basePrice,
                                    double discount, double finalPrice) {
}

