package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.Speciality;


import java.util.List;

public record CreateInstructorRequestDTO(String password, String email, String name, String surname,
                                         List<Speciality> specialityList){

}
