package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;

import java.time.LocalDate;

public record UpdateCourseRequestDTO(String title, String description, Speciality speciality, int quota, double basePrice,
                                     LocalDate firstDate, LocalDate lastDate) {

}
