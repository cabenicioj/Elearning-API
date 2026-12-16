package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;

import java.util.List;

public record InstructorProfileResponseDTO(Long id, String name, String surName, String email,
                                           List<Speciality> specialityList) {

}
