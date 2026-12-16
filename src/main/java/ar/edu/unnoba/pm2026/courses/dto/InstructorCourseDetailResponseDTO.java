package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;
import ar.edu.unnoba.pm2026.courses.model.StateCourse;

import java.time.LocalDate;

public record InstructorCourseDetailResponseDTO(Long id, String title, String description, Speciality speciality,
                                                int quota, double basePrice, LocalDate firstDate, LocalDate lastDate,
                                                StateCourse stateCourse, int enrolledCount) {

}
