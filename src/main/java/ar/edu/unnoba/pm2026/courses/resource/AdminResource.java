package ar.edu.unnoba.pm2026.courses.resource;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.Administrator;
import ar.edu.unnoba.pm2026.courses.service.AdminService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController //recibira en HTTP y respondera en JSON
@RequestMapping("/admin") //define URL para todos los endpoints de esta clase
public class AdminResource {

    private final AdminService adminService;

    public AdminResource(AdminService adminService) {
        this.adminService = adminService;
    }

    //recibe peticiones HTTP JSON en la ruta auth y devuelve JSON
    @PostMapping(path = "/auth", produces = "application/json")
    //autentica
    public ResponseEntity<?> authenticate(
            @RequestBody AdminAuthenticationRequestDTO dto) //convierte JSON del body en objeto DTO
    {
        try {
            String token = adminService.authenticate(dto);
            return ResponseEntity.ok(Map.of("token", token)); //devuelve HTTP 200 + token JWT
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401 con detalle del error
        }
    }

    //recibe peticiones HTTP JSON en la ruta accounts y devuelve JSON
    @PostMapping(path = "/accounts", produces = "application/json")
    //crea admin
    public ResponseEntity<?> createAdmin(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @RequestBody CreateAdminRequestDTO dto) //convierte JSON del body en objeto DTO
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            adminService.create(dto);
            return ResponseEntity.status(HttpStatus.CREATED).build(); //devuelve HTTP 201
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /accounts y devuelve JSON
    @GetMapping(path = "/accounts", produces = "application/json")
    //lista admins
    public ResponseEntity<?> listAdmins(
            @RequestHeader(value = "Authorization", required = false) String token) //extrae token JWT del header HTTP con valor authorization
    {
        try {
            adminService.authorize(token);
            return ResponseEntity.ok(adminService.findAll()); //devuelve HTTP 200 + lista de admins
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }
    }

    //recibe peticiones HTTP DELETE en la ruta /accounts/id y devuelve JSON
    @DeleteMapping(path = "/accounts/{id}", produces = "application/json")
    //elimina admin
    public ResponseEntity<?> deleteAdmin(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        Administrator current;

        try {
            current = adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            adminService.delete(id, current);
            return ResponseEntity.noContent().build(); //devuelve HTTP 204
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /approval-requests y devuelve JSON
    @GetMapping(path = "/approval-requests", produces = "application/json")
    //aprobaciones pendientes
    public ResponseEntity<?> getPendingApprovalRequests(
            @RequestHeader(value = "Authorization", required = false) String token) //extrae token JWT del header HTTP con valor authorization
    {

        try {
            adminService.authorize(token);
            return ResponseEntity.ok(adminService.getPendingApprovalRequests()); //devuelve HTTP 200 + lista de solicitudes pendientes
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }
    }

    //recibe peticiones HTTP PUT JSON en la ruta /approval-requests/id y devuelve JSON
    @PutMapping(path = "/approval-requests/{id}", produces = "application/json")
    //resolver aprobaciones
    public ResponseEntity<?> resolveApprovalRequest(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id, //captura numero de la URL
            @RequestBody ResolveApprovalRequestDTO dto) //convierte JSON del body en objeto DTO
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            adminService.resolveApprovalRequest(id, dto);
            return ResponseEntity.ok().build(); //devuelve HTTP 200
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /courses y devuelve JSON
    @GetMapping(path = "/courses", produces = "application/json")
    //cursos publicados
    public ResponseEntity<?> getPublishedCourses(
            @RequestHeader(value = "Authorization", required = false) String token) //extrae token JWT del header HTTP con valor authorization
    {

        try {
            adminService.authorize(token);
            return ResponseEntity.ok(adminService.getPublishedCourses()); //devuelve HTTP 200 + lista de cursos publicados
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }
    }

    //recibe HTTP GET en /courses/id y devuelve JSON
    @GetMapping(path = "/courses/{id}", produces = "application/json")
    //detales de Course
    public ResponseEntity<?> getCourseDetail(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getCourseDetail(id)); //devuelve HTTP 200 + detalles de Course
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /courses/id y devuelve JSON
    @GetMapping(path = "/courses/{id}/students", produces = "application/json")
    //Course de Students
    public ResponseEntity<?> getCourseStudents(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getCourseStudents(id)); //devuelve HTTP 200 + lista de estudiantes del curso
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /instructors y devuelve JSON
    @GetMapping(path = "/instructors", produces = "application/json")
    //instructores
    public ResponseEntity<?> getAllInstructors(
            @RequestHeader(value = "Authorization", required = false) String token)  //extrae token JWT del header HTTP con valor authorization
    {

        try {
            adminService.authorize(token);
            return ResponseEntity.ok(adminService.getAllInstructors()); //devuelve HTTP 200 + lista de instructores
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }
    }

    //recibe HTTP GET en /instructors/id y devuelve JSON
    @GetMapping(path = "/instructors/{id}", produces = "application/json")
    //Instructors detalles
    public ResponseEntity<?> getInstructorDetail(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getInstructorDetail(id)); //devuelve HTTP 200 + detalles del instructor
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /instructors/id/courses y devuelve JSON
    @GetMapping(path = "/instructors/{id}/courses", produces = "application/json")
    //Instructor Courses publicados
    public ResponseEntity<?> getInstructorPublishedCourses(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getInstructorPublishedCourses(id)); //devuelve HTTP 200 + lista de cursos publicados del instructor
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /instructors/id/courses/pending y devuelve JSON
    @GetMapping(path = "/instructors/{id}/courses/pending", produces = "application/json")
    //Instructor Courses pendientes
    public ResponseEntity<?> getInstructorPendingCourses(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getInstructorPendingCourses(id)); //devuelve HTTP 200 + lista de cursos pendientes del instructor
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /students y devuelve JSON
    @GetMapping(path = "/students", produces = "application/json")
    //todos los Students
    public ResponseEntity<?> getAllStudents(
            @RequestHeader(value = "Authorization", required = false) String token) //extrae token JWT del header HTTP con valor authorization
    {

        try {
            adminService.authorize(token);
            return ResponseEntity.ok(adminService.getAllStudents()); //devuelve HTTP 200 + lista de estudiantes
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }
    }

    //recibe HTTP GET en /students/id y devuelve JSON
    @GetMapping(path = "/students/{id}", produces = "application/json")
    //Student detalles
    public ResponseEntity<?> getStudentDetail(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL

    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getStudentDetail(id)); //devuelve HTTP 200 + detalles del estudiante
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /students/id/courses y devuelve JSON
    @GetMapping(path = "/students/{id}/courses", produces = "application/json")
    //Student Courses
    public ResponseEntity<?> getStudentCourses(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getStudentCourses(id)); //devuelve HTTP 200 + lista de cursos del estudiante
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /reports/revenue y devuelve JSON
    @GetMapping(path = "/reports/revenue", produces = "application/json")
    //reportes globales
    public ResponseEntity<?> getGlobalRevenue(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate, //@RequestParam captura dato de la URL post ?
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) //@Data transforma txt a Date
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getGlobalRevenue(fromDate, toDate)); //devuelve HTTP 200 + reporte global de ingresos
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    @GetMapping(path = "/reports/courses-revenue", produces = "application/json")
    //reporte Course
    public ResponseEntity<?> getCoursesRevenue(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate, //@RequestParam captura dato de la URL post ?
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) //@Data transforma txt a Date
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getCoursesRevenue(fromDate, toDate)); //devuelve HTTP 200 + reporte de ingresos por curso
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    @GetMapping(path = "/reports/enrollments", produces = "application/json")
    //reporte de inscripciones
    public ResponseEntity<?> getEnrollmentsReport(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate, //@RequestParam captura dato de la URL post ?
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) //@Data transforma txt a Date
    {

        try {
            adminService.authorize(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(adminService.getEnrollmentsReport(fromDate, toDate)); //devuelve HTTP 200 + reporte de inscripciones
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

}
