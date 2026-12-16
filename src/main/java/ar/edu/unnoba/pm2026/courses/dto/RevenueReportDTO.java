package ar.edu.unnoba.pm2026.courses.dto;

import java.time.LocalDate;

public record RevenueReportDTO(LocalDate fromDate, LocalDate toDate, double totalRevenue) {


}
