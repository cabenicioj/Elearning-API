package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity //representara una tabla en la BD
@Table (name="courses") //nombre de la tabla
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;

    @Column(nullable = false, unique = true) //obligatorio y unico
    private String title;
    private String description;
    private LocalDate firstDate;
    private LocalDate lastDate;
    private int quota;
    private double basePrice;

    @Enumerated(EnumType.STRING) //enum en texto
    private Speciality speciality;

    @ManyToOne //N a 1
    @JoinColumn(name="instructor_id") //nombre de la columna fk
    private Instructor instructor;

    @Enumerated(EnumType.STRING) //enum en texto
    private StateCourse stateCourse;

    @OneToMany(mappedBy ="course") //1 a N + fk en atributo course de la tabla Enrollment
    private List<Enrollment> enrollments= new ArrayList<>();

    @OneToMany(mappedBy = "course") //1 a N + fk en atributo course de la tabla ApprovalRequest
    private List<ApprovalRequest> approvalRequests= new ArrayList<>();

    public Course() {
        this.stateCourse = StateCourse.DRAFT;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getFirstDate() {
        return firstDate;
    }
    public void setFirstDate(LocalDate firstDate) {
        this.firstDate = firstDate;
    }

    public LocalDate getLastDate() {
        return lastDate;
    }
    public void setLastDate(LocalDate lastDate) {
        this.lastDate = lastDate;
    }

    public int getQuota() {
        return quota;
    }
    public void setQuota(int quota) {
        this.quota = quota;
    }

    public double getBasePrice() {
        return basePrice;
    }
    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public Speciality getSpeciality() {
        return speciality;
    }
    public void setSpeciality(Speciality speciality) {
        this.speciality = speciality;
    }

    public Instructor getInstructor() {
        return instructor;
    }
    public void setInstructor(Instructor creator) {
        this.instructor = creator;
    }

    public StateCourse getStateCourse() {
        return stateCourse;
    }
    public void setStateCourse(StateCourse stateCourse) {
        this.stateCourse = stateCourse;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }
    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

    public List<ApprovalRequest> getApprovalRequests() {
        return approvalRequests;
    }
    public void setApprovalRequests(List<ApprovalRequest> approvalRequests) {this.approvalRequests = approvalRequests;}


}
