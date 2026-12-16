package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity //representara una tabla en la BD
@Table(name="instructors") //nombre de la tabla
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;
    private String name;
    private String surname;

    @Column(nullable = false, unique = true) //obligatorio y unico
    private String email;
    private String password;

    @ElementCollection //coleccion + creacion tabla secundaria
    @Enumerated(EnumType.STRING) //enum en texto
    private List<Speciality> specialities;

    @OneToMany(mappedBy = "instructor") //1 a N + fk en atributo instructor de la tabla Course
    private List<Course> courses = new ArrayList<>();

    public Instructor() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {return surname;}
    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String mail) {
        this.email = mail;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public List<Speciality> getSpecialities() {
        return specialities;
    }
    public void setSpecialities(List<Speciality> specialities) {
        this.specialities = specialities;
    }

    public List<Course> getCourses() {
        return courses;
    }
    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

}
