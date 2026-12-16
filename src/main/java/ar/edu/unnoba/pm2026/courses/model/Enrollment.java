package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity //representara una tabla en la BD
@Table(name = "enrollments") //nombre de la tabla
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;
    private LocalDate dateMade;
    private double finalPrice;

    @ManyToOne //N a 1
    @JoinColumn(name="student_id") //nombre de la columna fk
    private Student student;

    @ManyToOne //N a 1
    @JoinColumn(name="course_id") //nombre de la columna fk
    private Course course;

    public Enrollment() {}

    public Long getId() {return id;}
    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateMade() {
        return dateMade;
    }
    public void setDateMade(LocalDate dateMade) {
        this.dateMade = dateMade;
    }

    public double getFinalPrice() {
        return finalPrice;
    }
    public void setFinalPrice(double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public Student getStudent() {
        return student;
    }
    public void setStudent(Student student) {
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }
    public void setCourse(Course course) {
        this.course = course;
    }

}
