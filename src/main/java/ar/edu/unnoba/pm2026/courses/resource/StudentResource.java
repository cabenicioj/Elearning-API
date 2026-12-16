package ar.edu.unnoba.pm2026.courses.resource;

import ar.edu.unnoba.pm2026.courses.dto.CreateEnrollmentRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.CreateStudentRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.EnrollmentResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.StudentAuthenticationRequestDTO;
import ar.edu.unnoba.pm2026.courses.model.Student;
import ar.edu.unnoba.pm2026.courses.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController //recibira en HTTP y respondera en JSON
public class StudentResource {

    private final StudentService studentService;

    public StudentResource(StudentService studentService) {
        this.studentService = studentService;
    }

    //recibe peticiones HTTP JSON en la ruta students y devuelve JSON
    @PostMapping(path = "/students", produces = "application/json")
    // registro de estudiante
    public ResponseEntity<?> register(
            @RequestBody CreateStudentRequestDTO dto) { //convierte JSON del body en objeto DTO

        if (dto == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", "El body de la request es obligatorio"));
        }

        Student student = new Student();
        student.setName(dto.name());
        student.setSurname(dto.lastname());
        student.setDni(dto.dni());
        student.setEmail(dto.email());
        student.setPassword(dto.password());

        try {
            studentService.create(student);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Estudiante registrado exitosamente")); //devuelve HTTP 201 + confirmacion
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe peticiones HTTP JSON en la ruta students/auth y devuelve JSON
    @PostMapping(path = "/students/auth", produces = "application/json")
    // autenticación de estudiante
    public ResponseEntity<?> authenticate(
            @RequestBody StudentAuthenticationRequestDTO dto) { //convierte JSON del body en objeto DTO

        try {
            String token = studentService.authenticate(dto);
            return ResponseEntity.ok(Map.of("token", token)); //devuelve HTTP 200 + token jwt
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401
        }
    }

    //recibe HTTP GET en /student/courses/available y devuelve JSON
    @GetMapping(path = "/student/courses/available", produces = "application/json")
    // listar cursos disponibles para inscripción
    public ResponseEntity<?> getAvailableCourses(
            @RequestHeader(value = "Authorization", required = false) String token) {
        //extrae token JWT del header HTTP con valor authorization

        Student student;
        try {
            student = studentService.authorize(token);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        return ResponseEntity.ok(studentService.getAvailableCourses(student)); //devuelve HTTP 200 + cursos disponibles p Student
    }

    //recibe HTTP GET en /student/courses/id y devuelve JSON
    @GetMapping(path = "/student/courses/{id}", produces = "application/json")
    // detalle de un curso
    public ResponseEntity<?> getCourseDetail(
            @RequestHeader(value = "Authorization", required = false) String token,
            //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long id) //captura numero de la URL
    {
        Student student;
        try {
            student = studentService.authorize(token);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            return ResponseEntity.ok(studentService.getCourseDetail(id, student)); //devuelve HTTP 200 + Course detalles
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe peticiones HTTP JSON en la ruta students/enrollments y devuelve JSON
    @PostMapping(path = "/student/enrollments", produces = "application/json")
    // inscripción a un curso
    public ResponseEntity<?> enroll(
            @RequestHeader(value = "Authorization", required = false) String token,
            //extrae token JWT del header HTTP con valor authorization
            @RequestBody CreateEnrollmentRequestDTO dto) //convierte JSON del body en objeto DTO
    {
        Student student;
        try {
            student = studentService.authorize(token);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        try {
            Long courseId = dto != null ? dto.courseId() : null;
            EnrollmentResponseDTO response = studentService.enroll(courseId, student);
            return ResponseEntity.status(HttpStatus.CREATED).body(response); //devuelve HTTP 201 + datos de inscripcion
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); //devuelve HTTP 409
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage())); //devuelve HTTP 400
        }
    }

    //recibe HTTP GET en /student/enrollments y devuelve JSON
    @GetMapping(path = "/students/enrollments", produces = "application/json")
    // listar cursos inscriptos del estudiante
    public ResponseEntity<?> getEnrollments(
            @RequestHeader(value = "Authorization", required = false) String token)
            //extrae token JWT del header HTTP con valor authorization

    {
        Student student;
        try {
            student = studentService.authorize(token);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage())); //devuelve HTTP 401
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); //devuelve HTTP 403
        }

        return ResponseEntity.ok(studentService.getEnrollments(student)); //devuelve HTTP 200 + inscripciones de Student
    }

}
