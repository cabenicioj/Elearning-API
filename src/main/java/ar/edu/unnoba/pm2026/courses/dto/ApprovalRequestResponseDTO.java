package ar.edu.unnoba.pm2026.courses.dto;

import ar.edu.unnoba.pm2026.courses.model.StateAR;

import java.util.Date;

public record ApprovalRequestResponseDTO(Long id, Long courseId, String courseTitle, String instructorName,
                                         Date requestDate, Date resolutionDate, StateAR state,
                                         String instructorComment, String adminComment) {

}
