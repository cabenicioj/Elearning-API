package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.*;
import ar.edu.unnoba.pm2026.courses.model.*;
import ar.edu.unnoba.pm2026.courses.repository.*;
import ar.edu.unnoba.pm2026.courses.util.JwtTokenUtil;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service //pertenece a la capa de logica
public class AdminServiceImp implements AdminService {

    private final AdministratorRepository adminRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    public AdminServiceImp(AdministratorRepository adminRepository, ApprovalRequestRepository approvalRequestRepository,
                           CourseRepository courseRepository, InstructorRepository instructorRepository,
                           StudentRepository studentRepository, EnrollmentRepository enrollmentRepository,
                           PasswordEncoder passwordEncoder, JwtTokenUtil jwtTokenUtil) {

        this.adminRepository = adminRepository;
        this.approvalRequestRepository = approvalRequestRepository;
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    public String authenticate(AdminAuthenticationRequestDTO dto) throws Exception {
        if (dto == null || dto.email() == null || dto.password() == null) {
            throw new Exception("Credenciales inválidas");
        }

        Administrator admin = adminRepository.findByEmail(dto.email());

        if (admin == null || !passwordEncoder.verify(dto.password(), admin.getPassword())) {
            throw new Exception("Credenciales inválidas");
        }

        return jwtTokenUtil.generateToken(admin.getEmail(), "ADMIN");
    }

    @Override
    public Administrator authorize(String token) throws Exception {
        if (token == null || !jwtTokenUtil.verifyRole(token, "ADMIN")) {
            throw new Exception("Token inválido o sin permisos de administrador");
        }

        String email = jwtTokenUtil.getSubject(token);
        Administrator admin = adminRepository.findByEmail(email);

        if (admin == null) {
            throw new Exception("Administrador no encontrado");
        }
        return admin;
    }

    @Override
    public void create(CreateAdminRequestDTO dto) throws Exception {
        if (dto == null || dto.email() == null || dto.email().isBlank()
                || dto.password() == null || dto.password().isBlank() || dto.name() == null || dto.name().isBlank()
                || dto.lastName() == null || dto.lastName().isBlank()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios");
        }

        if (adminRepository.findByEmail(dto.email()) != null) {
            throw new IllegalStateException("Ya existe un administrador con ese email");
        }

        Administrator admin = new Administrator();
        admin.setEmail(dto.email());
        admin.setPassword(passwordEncoder.encode(dto.password()));
        admin.setName(dto.name());
        admin.setSurname(dto.lastName());
        adminRepository.save(admin);
    }

    @Override
    public List<AdminResponseDTO> findAll() {
        return adminRepository.findAll().stream()
                .map(a -> new AdminResponseDTO(a.getName(), a.getSurname(), a.getEmail(), a.getId()))
                .toList();
    }

    @Override
    public void delete(Long id, Administrator currentAdmin) throws Exception {
        if (currentAdmin.getId().equals(id)) {
            throw new IllegalStateException("Un administrador no puede eliminarse a sí mismo");
        }

        Administrator target = adminRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Administrador no encontrado"));
        adminRepository.delete(target);
    }

    @Override
    public List<ApprovalRequestResponseDTO> getPendingApprovalRequests() {
        return approvalRequestRepository.findByState(StateAR.SUBMITTED).stream()
                .map(this::toApprovalResponseDTO)
                .toList();
    }

    @Override
    //resuelve inscripciones
    public void resolveApprovalRequest(Long id, ResolveApprovalRequestDTO dto) throws Exception {
        if (dto == null || dto.state() == null
                || (dto.state() != StateAR.APPROVED && dto.state() != StateAR.REJECTED)) {
            throw new IllegalArgumentException("Estado inválido (debe ser APPROVED o REJECTED)");
        }

        ApprovalRequest ar = approvalRequestRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Solicitud no encontrada"));

        if (ar.getState() != StateAR.SUBMITTED) {
            throw new IllegalArgumentException("La solicitud ya fue resuelta");
        }

        ar.setState(dto.state());
        ar.setCommentAdmin(dto.adminComment());
        ar.setResolutionDate(new Date());

        Course course = ar.getCourse();
        if (dto.state() == StateAR.APPROVED) {
            course.setStateCourse(StateCourse.PUBLISHED);
        } else {
            course.setStateCourse(StateCourse.DRAFT);
        }

        courseRepository.save(course);
        approvalRequestRepository.save(ar);
    }

    @Override
    public List<AdminCourseSummaryDTO> getPublishedCourses() {
        return courseRepository.findByStateCourseOrderByFirstDate(StateCourse.PUBLISHED).stream()
                .map(this::toCourseSummaryDTO)
                .toList();
    }

    @Override
    public AdminCourseSummaryDTO getCourseDetail(Long id) throws Exception {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Curso no encontrado"));
        return toCourseSummaryDTO(course);
    }

    @Override
    public List<CourseEnrolledStudentDTO> getCourseStudents(Long id) throws Exception {
        if (!courseRepository.existsById(id)) {
            throw new NoSuchElementException("Curso no encontrado");
        }

        return enrollmentRepository.findByCourseId(id).stream()
                .map(e -> new CourseEnrolledStudentDTO(e.getStudent().getId(), e.getStudent().getName(),
                        e.getStudent().getSurname(), e.getStudent().getDni(), e.getStudent().getEmail(),
                        e.getDateMade(), e.getFinalPrice()))
                .toList();
    }

    @Override
    public List<AdminInstructorSummaryDTO> getAllInstructors() {
        return instructorRepository.findAll().stream()
                .map(this::toInstructorSummaryDTO)
                .toList();
    }

    @Override
    public AdminInstructorSummaryDTO getInstructorDetail(Long id) throws Exception {
        Instructor instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Instructor no encontrado"));
        return toInstructorSummaryDTO(instructor);
    }

    @Override
    public List<AdminCourseSummaryDTO> getInstructorPublishedCourses(Long id) throws Exception {
        if (!instructorRepository.existsById(id)) {
            throw new NoSuchElementException("Instructor no encontrado");
        }
        return courseRepository.findByInstructorIdAndStateCourse(id, StateCourse.PUBLISHED).stream()
                .map(this::toCourseSummaryDTO)
                .toList();
    }

    @Override
    public List<AdminCourseSummaryDTO> getInstructorPendingCourses(Long id) throws Exception {
        if (!instructorRepository.existsById(id)) {
            throw new NoSuchElementException("Instructor no encontrado");
        }
        return courseRepository.findByInstructorIdAndStateCourse(id, StateCourse.PENDING_APPROVAL).stream()
                .map(this::toCourseSummaryDTO)
                .toList();
    }

    @Override
    public List<AdminStudentSummaryDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::toStudentSummaryDTO)
                .toList();
    }

    @Override
    public AdminStudentSummaryDTO getStudentDetail(Long id) throws Exception {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Estudiante no encontrado"));
        return toStudentSummaryDTO(student);
    }

    @Override
    public List<AdminCourseSummaryDTO> getStudentCourses(Long id) throws Exception {
        if (!studentRepository.existsById(id)) {
            throw new NoSuchElementException("Estudiante no encontrado");
        }
        return enrollmentRepository.findByStudentIdOrderByDateMadeDesc(id).stream()
                .map(e -> toCourseSummaryDTO(e.getCourse()))
                .toList();
    }

    @Override
    //ingresos globales
    public RevenueReportDTO getGlobalRevenue(LocalDate fromDate, LocalDate toDate) throws Exception {
        List<Enrollment> enrollments = getEnrollmentsInDateRange(fromDate, toDate);
        double total = enrollments.stream().mapToDouble(Enrollment::getFinalPrice).sum();
        return new RevenueReportDTO(fromDate, toDate, total);
    }

    @Override
    //ingresos por cursos
    public List<CourseRevenueReportDTO> getCoursesRevenue(LocalDate fromDate, LocalDate toDate) throws Exception {
        List<Enrollment> enrollments = getEnrollmentsInDateRange(fromDate, toDate);

        Map<Course, List<Enrollment>> byCourse = enrollments.stream()
                .collect(Collectors.groupingBy(Enrollment::getCourse));

        return byCourse.entrySet().stream() //recorre cada par (curso e inscripcion) transformandolo en DTO de reporte
                .map(entry -> new CourseRevenueReportDTO(
                        entry.getKey().getId(), entry.getKey().getTitle(), entry.getValue().size(),
                        entry.getValue().stream().mapToDouble(Enrollment::getFinalPrice).sum()))
                .toList();
    }

    @Override
    public List<EnrollmentReportDTO> getEnrollmentsReport(LocalDate fromDate, LocalDate toDate) throws Exception {
        List<Enrollment> enrollments = getEnrollmentsInDateRange(fromDate, toDate);
        return enrollments.stream()
                .map(e -> new EnrollmentReportDTO(e.getId(), e.getDateMade(),
                        e.getCourse().getTitle(), e.getStudent().getEmail(), e.getCourse().getBasePrice(),
                        e.getFinalPrice()))
                .toList();
    }

    //metodo auxiliar para obtener inscripciones en un rango de fechas
    private List<Enrollment> getEnrollmentsInDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Rango de fechas inválido");
        }
        return enrollmentRepository.findByDateMadeBetween(fromDate, toDate);
    }

    //metodo auxiliar q convierte ApprovalRequest en DTO con datos de la solicitud
    private ApprovalRequestResponseDTO toApprovalResponseDTO(ApprovalRequest ar) {
        Course c = ar.getCourse();
        String instName = c.getInstructor() != null
                ? (c.getInstructor().getName() + " " + c.getInstructor().getSurname()).trim()
                : "";

        return new ApprovalRequestResponseDTO(ar.getId(), c.getId(), c.getTitle(), instName, ar.getRequestDate(),
                ar.getResolutionDate(), ar.getState(), ar.getCommentInstructor(), ar.getCommentAdmin());
    }

    //metodo auxiliar q convierte Course en resumen con su cantidad de alumnos?
    private AdminCourseSummaryDTO toCourseSummaryDTO(Course c) {
        long enrolled = enrollmentRepository.countByCourseId(c.getId());
        String instName = c.getInstructor() != null
                ? (c.getInstructor().getName() + " " + c.getInstructor().getSurname()).trim()
                : "";

        return new AdminCourseSummaryDTO(c.getId(), c.getTitle(), c.getDescription(), c.getFirstDate(), c.getLastDate(),
                c.getQuota(), enrolled, c.getBasePrice(), c.getSpeciality(), c.getStateCourse(), instName);
    }

    //metodo auxiliar q convierte Instructor en resumen con datos de sus cursos
    private AdminInstructorSummaryDTO toInstructorSummaryDTO(Instructor i) {
        List<Course> courses = courseRepository.findByInstructorId(i.getId());
        long published = courses.stream().filter(c -> c.getStateCourse() == StateCourse.PUBLISHED).count();
        return new AdminInstructorSummaryDTO(i.getId(), i.getName(), i.getSurname(), i.getEmail(), i.getSpecialities(),
                courses.size(), published);
    }

    //metodo auxiliar q convierte Student en resumen con cantidad total de inscripciones
    private AdminStudentSummaryDTO toStudentSummaryDTO(Student s) {
        int count = enrollmentRepository.findByStudentIdOrderByDateMadeDesc(s.getId()).size();
        return new AdminStudentSummaryDTO(s.getId(), s.getName(), s.getSurname(), s.getDni(), s.getEmail(), count);
    }
}