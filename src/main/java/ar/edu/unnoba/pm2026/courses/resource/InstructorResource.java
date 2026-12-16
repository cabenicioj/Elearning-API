package ar.edu.unnoba.pm2026.courses.resource;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.ApprovalRequest;
import ar.edu.unnoba.pm2026.courses.model.Course;
import ar.edu.unnoba.pm2026.courses.model.Instructor;
import ar.edu.unnoba.pm2026.courses.service.AuthenticationService;
import ar.edu.unnoba.pm2026.courses.service.AuthorizationService;
import ar.edu.unnoba.pm2026.courses.service.CourseService;
import ar.edu.unnoba.pm2026.courses.service.InstructorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController //recibira en HTTP y respondera en JSON
@RequestMapping("/instructor") //define URL para todos los endpoints de esta clase
public class InstructorResource {

    private final InstructorService instructorService;
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;
    private final CourseService courseService;

    public InstructorResource(InstructorService instructorService, AuthenticationService authenticationService,
            AuthorizationService authorizationService, CourseService courseService) {
        this.instructorService = instructorService;
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
        this.courseService = courseService;
    }

    @PostMapping //recibe peticiones HTTP JSON en la ruta instructor
    public ResponseEntity<String> createInstructor(@RequestBody CreateInstructorRequestDTO requestDto) {
        //convierte JSON del body en objeto DTO

        //mapeo de datos del DTO a instructor
        Instructor nuevoInstructor = new Instructor();
        nuevoInstructor.setEmail(requestDto.email());
        nuevoInstructor.setPassword(requestDto.password());
        nuevoInstructor.setName(requestDto.name());
        nuevoInstructor.setSurname(requestDto.surname());
        nuevoInstructor.setSpecialities(requestDto.specialityList());

        try {
            //delega logica y guardado a service
            instructorService.create(nuevoInstructor);
            //devuelve HTTP 201 por exito
            return ResponseEntity.status(HttpStatus.CREATED).body("creado exitosamente");

        } catch (Exception e) {
            //devuelve HTTP 409 por error
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }

    }

    @PostMapping(path="/auth", produces="application/json") //recibe HTTP JSON en la ruta /auth y devuelve JSON
    public ResponseEntity<?> authentication(@RequestBody InstructorAuthenticationRequestDTO requestDto) {
        //convierte JSON del body en objeto DTO

        //mapeo para armar un instructor
        Instructor instructor = new Instructor();
        instructor.setEmail(requestDto.email());
        instructor.setPassword(requestDto.password());

        try {
            String token = authenticationService.authenticate(instructor); //delega verificacion a capa service
            return ResponseEntity.ok(Map.of("token", token)); //devuelve HTTP 200 con "token : Bearer..."
        } catch (Exception e) {
            //devuelve HTTP 401 con detalle del error
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }

    }

    @GetMapping(path = "/courses", produces = "application/json") //recibe HTTP GET en /courses y devuelve JSON
    public ResponseEntity<?> getCourses(
            @RequestHeader(value = "Authorization", required = false) String token) {
        //extrae token JWT del header HTTP con valor authorization

        try {
            Instructor instructor = authorizationService.authorize(token);
            List<Course> courses = courseService.getCoursesByInstructorId(instructor.getId());
            //mapea cada Course a su DTO de respuesta
            List<InstructorCoursesResponseDTO> coursesDTO = courses.stream()
                    .map(course -> new InstructorCoursesResponseDTO(course.getId(), course.getTitle(),
                            course.getDescription())).toList();
            return ResponseEntity.ok(coursesDTO); //devuelve HTTP 200 + listas de Course
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN) //devuelve HTTP 403
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Acceso denegado"));
        }
    }

    //recibe HTTP GET en /courses/id y devuelve JSON
    @GetMapping(path = "/courses/{courseId}", produces = "application/json")
    //detalles de Course
    public ResponseEntity<?> getCourseDetail(
            @RequestHeader(value = "Authorization", required = false) String token,
            //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long courseId) //captura numero de la URL
    {
        try {
            Instructor instructor = authorizationService.authorize(token);
            Course course = courseService.getCourseByIdForInstructor(instructor, courseId);
            return ResponseEntity.ok(toDetailDTO(course)); //devuelve HTTP 200 + detalles de Course
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al obtener el curso"));
        }
    }

    //recibe peticiones HTTP JSON en la ruta /courses y devuelve JSON
    @PostMapping(path = "/courses", produces = "application/json")
    //crea Course
    public ResponseEntity<?> createCourse(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @RequestBody CreateCourseRequestDTO requestDto) //convierte JSON del body en objeto DTO
    {

        try {
            Instructor instructor = authorizationService.authorize(token);
            Course created = courseService.createCourse(instructor, requestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDetailDTO(created)); //devuelve HTTP 201 + detalles de Course
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al crear el curso"));
        }
    }

    //recibe peticiones HTTP PUT JSON en la ruta /courses/id y devuelve JSON
    @PutMapping(path = "/courses/{courseId}", produces = "application/json")
    //actualiza Course
    public ResponseEntity<?> updateCourse(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long courseId, //captura numero de la URL
            @RequestBody UpdateCourseRequestDTO requestDto) //convierte JSON del body en objeto DTO
    {

        try {
            Instructor instructor = authorizationService.authorize(token);
            Course updated = courseService.updateCourse(instructor, courseId, requestDto);
            return ResponseEntity.ok(toDetailDTO(updated)); //devuelve HTTP 200 + detalles de Course
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al actualizar el curso"));
        }
    }

    //recibe peticiones HTTP DELETE en la ruta /courses/id y devuelve JSON
    @DeleteMapping(path = "/courses/{courseId}", produces = "application/json")
    //elimina Course
    public ResponseEntity<?> deleteCourse(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long courseId) //captura numero de la URL
    {

        try {
            Instructor instructor = authorizationService.authorize(token);
            courseService.deleteCourse(instructor, courseId);
            return ResponseEntity.ok(Map.of("message", "Curso eliminado exitosamente")); //devuelve HTTP 200 + confirmacion
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al eliminar el curso"));
        }
    }

    //recibe peticiones HTTP JSON en la ruta /courses/id/approval-request y devuelve JSON
    @PostMapping(path = "/courses/{courseId}/approval-request", produces = "application/json")
    //solicitud de aprobacion
    public ResponseEntity<?> submitApprovalRequest(
            @RequestHeader(value = "Authorization", required = false) String token, //extrae token JWT del header HTTP con valor authorization
            @PathVariable Long courseId, //captura numero de la URL
            @RequestBody(required = false) Map<String, String> body) //convierte JSON del body en objeto DTO
    {

        try {
            Instructor instructor = authorizationService.authorize(token);
            String comment = (body != null && body.containsKey("comment")) ? body.get("comment") : "";
            ApprovalRequest request = courseService.submitApprovalRequest(instructor, courseId, comment);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", request.getId(),
                    "courseId", request.getCourse().getId(), "state", request.getState(),
                    "requestDate", request.getRequestDate())); //devuelve HTTP 201 + datos de la solicitud
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) //devuelve HTTP 400
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Error al enviar solicitud de aprobación"));
        }
    }

    //recibe HTTP GET en /earnings y devuelve JSON
    @GetMapping(path = "/earnings", produces = "application/json")
    //reporte de ganancias
    public ResponseEntity<?> getEarningsReport(
            @RequestHeader(value = "Authorization", required = false) String token)
    //extrae token JWT del header HTTP con valor authorization
    {
        try {
            Instructor instructor = authorizationService.authorize(token);
            List<InstructorEarningsReportDTO> report = courseService.getEarningsReport(instructor);
            return ResponseEntity.ok(report); //devuelve HTTP 200 + lista de reportes
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN) //devuelve HTTP 403
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Acceso denegado"));
        }
    }

    //metodo auxiliar para obtener detalles de un Course
    private InstructorCourseDetailResponseDTO toDetailDTO(Course course) {
        int enrolledCount = course.getEnrollments() != null ? course.getEnrollments().size() : 0;
        return new InstructorCourseDetailResponseDTO(course.getId(), course.getTitle(), course.getDescription(),
                course.getSpeciality(), course.getQuota(), course.getBasePrice(), course.getFirstDate(),
                course.getLastDate(), course.getStateCourse(), enrolledCount);
    }

}