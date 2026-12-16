package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity //representara una tabla en la BD
@Table(name="students") //nombre de la tabla
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;
    private String name;
    private String surname;

    @Column(nullable = false, unique = true) //obligatorio y unico
    private String email;

    @Column(nullable = false, unique = true) //obligatorio y unico
    private String dni;
    private String password;

    @OneToMany(mappedBy = "student") //1 a N + fk en atributo student de la tabla Enrollment
    private List<Enrollment> enrollments= new ArrayList<>();

    public Student() {}

    public Long getId() {return id;}
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getDni() {
        return dni;
    }
    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }
    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

}
