package ar.edu.unnoba.pm2026.courses.service;

import ar.edu.unnoba.pm2026.courses.dto.EnrollmentResponseDTO;
import ar.edu.unnoba.pm2026.courses.dto.StudentAuthenticationRequestDTO;
import ar.edu.unnoba.pm2026.courses.dto.StudentCourseResponseDTO;
import ar.edu.unnoba.pm2026.courses.model.Course;
import ar.edu.unnoba.pm2026.courses.model.Enrollment;
import ar.edu.unnoba.pm2026.courses.model.StateCourse;
import ar.edu.unnoba.pm2026.courses.model.Student;
import ar.edu.unnoba.pm2026.courses.repository.CourseRepository;
import ar.edu.unnoba.pm2026.courses.repository.EnrollmentRepository;
import ar.edu.unnoba.pm2026.courses.repository.StudentRepository;
import ar.edu.unnoba.pm2026.courses.util.JwtTokenUtil;
import ar.edu.unnoba.pm2026.courses.util.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;


@Service //pertenece a la capa de logica
public class StudentServiceImp implements StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    public StudentServiceImp(StudentRepository studentRepository, CourseRepository courseRepository,
                             EnrollmentRepository enrollmentRepository, PasswordEncoder passwordEncoder,
                             JwtTokenUtil jwtTokenUtil) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    public void create(Student student) throws Exception {
        if (student == null || isBlank(student.getName()) || isBlank(student.getSurname())
                || isBlank(student.getDni()) || isBlank(student.getEmail()) || isBlank(student.getPassword())) {
            throw new IllegalArgumentException("Todos los campos son obligatorios");
        }
        if (studentRepository.findByEmail(student.getEmail()) != null) {
            throw new IllegalStateException("Ya existe estudiante con ese email");
        }
        if (studentRepository.existsByDni(student.getDni())) {
            throw new IllegalStateException("Ya existe estudiante con ese DNI");
        }
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentRepository.save(student);
    }

    @Override
    public String authenticate(StudentAuthenticationRequestDTO dto) throws Exception {
        if (dto == null || dto.email() == null || dto.password() == null) {
            throw new Exception("Credenciales inválidas");
        }

        Student student = studentRepository.findByEmail(dto.email());
        if (student == null || !passwordEncoder.verify(dto.password(), student.getPassword())) {
            throw new Exception("Credenciales inválidas");
        }

        return jwtTokenUtil.generateToken(student.getEmail(), "STUDENT");
    }

    @Override
    public Student authorize(String token) throws Exception {
        if (token == null || !jwtTokenUtil.verify(token)) {
            throw new SecurityException("Token inválido o ausente");
        }

        if (!jwtTokenUtil.verifyRole(token, "STUDENT")) {
            throw new IllegalAccessException("No tenés permisos de estudiante");
        }

        String email = jwtTokenUtil.getSubject(token);
        Student student = studentRepository.findByEmail(email);
        if (student == null) {
            throw new SecurityException("Estudiante no encontrado");
        }

        return student;
    }

    @Override
    public Student findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    @Override
    public List<StudentCourseResponseDTO> getAvailableCourses(Student student) {
        LocalDate hoy = LocalDate.now(); //se obtiene fecha actual xq la condicion es cursos disponibles HOY
        return courseRepository.findByStateCourseOrderByFirstDate(StateCourse.PUBLISHED).stream()
                .filter(c -> c.getFirstDate() != null && c.getFirstDate().isAfter(hoy))
                .filter(c -> enrollmentRepository.countByCourseId(c.getId()) < c.getQuota())
                .filter(c -> !enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), c.getId()))
                .map(c -> toStudentCourseDTO(c, student, false))
                .toList();
    }

    @Override
    public StudentCourseResponseDTO getCourseDetail(Long courseId, Student student) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Curso no encontrado"));

        if (course.getStateCourse() != StateCourse.PUBLISHED) {
            throw new NoSuchElementException("Curso no disponible");
        }

        boolean alreadyEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId);
        return toStudentCourseDTO(course, student, alreadyEnrolled);
    }

    @Override
    public EnrollmentResponseDTO enroll(Long courseId, Student student) {
        if (courseId == null) {
            throw new IllegalArgumentException("El courseId es obligatorio");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Curso no encontrado"));

        if (course.getStateCourse() != StateCourse.PUBLISHED) {
            throw new NoSuchElementException("El curso no está publicado");
        }
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new IllegalStateException("Ya estás inscripto en este curso");
        }
        if (course.getFirstDate() == null || !course.getFirstDate().isAfter(LocalDate.now())) {
            throw new IllegalStateException("La fecha de inicio del curso ya venció");
        }
        if (enrollmentRepository.countByCourseId(courseId) >= course.getQuota()) {
            throw new IllegalStateException("El curso no tiene cupos disponibles");
        }

        double finalPrice = calculateApplicablePrice(course, student);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setDateMade(LocalDate.now());
        enrollment.setFinalPrice(finalPrice);

        Enrollment saved = enrollmentRepository.save(enrollment);
        return toEnrollmentDTO(saved);
    }

    @Override
    public List<EnrollmentResponseDTO> getEnrollments(Student student) {
        return enrollmentRepository.findByStudentIdOrderByDateMadeDesc(student.getId()).stream()
                .map(this::toEnrollmentDTO)
                .toList();
    }

    private double calculateApplicablePrice(Course course, Student student) {
        LocalDate today = LocalDate.now();
        List<Enrollment> previousEnrollments = enrollmentRepository.findByStudentIdOrderByDateMade(student.getId());

        for (Enrollment enrollment : previousEnrollments) {
            boolean sameSpeciality = enrollment.getCourse().getSpeciality() == course.getSpeciality();
            boolean sameMonth = enrollment.getDateMade().getMonth() == today.getMonth()
                    && enrollment.getDateMade().getYear() == today.getYear();

            //devolvemos el precio del curso con un 25% de descuento para los estudiantes que se inscriben en mas de un curso con
            // la misma especialidad y dentro del mismo mes.
            if (sameSpeciality && sameMonth) {
                return course.getBasePrice() * 0.75;
            }
        }

        return course.getBasePrice();
    }

    //convierte Course en DTO personalizado
    private StudentCourseResponseDTO toStudentCourseDTO(Course course, Student student, boolean alreadyEnrolled) {
        int enrolledCount = (int) enrollmentRepository.countByCourseId(course.getId());
        int availableQuota = Math.max(0, course.getQuota() - enrolledCount);

        //arma nombre del instructor
        String instructorName = course.getInstructor() != null
                ? (course.getInstructor().getName() + " " + course.getInstructor().getSurname()).trim()
                : "";
        double applicablePrice = calculateApplicablePrice(course, student);

        return new StudentCourseResponseDTO(
                course.getId(), course.getTitle(), course.getDescription(), course.getFirstDate(),
                course.getLastDate(), course.getSpeciality(), course.getBasePrice(), course.getQuota(), availableQuota,
                instructorName, applicablePrice, alreadyEnrolled
        );
    }

    //convierte Enrollment en su DTO
    private EnrollmentResponseDTO toEnrollmentDTO(Enrollment enrollment) {
        Course course = enrollment.getCourse();
        double basePrice = course.getBasePrice();
        double finalPrice = enrollment.getFinalPrice();
        double discount = basePrice - finalPrice;

        return new EnrollmentResponseDTO(
                enrollment.getId(), enrollment.getDateMade(), course.getId(),
                course.getTitle(), basePrice, discount, finalPrice
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
