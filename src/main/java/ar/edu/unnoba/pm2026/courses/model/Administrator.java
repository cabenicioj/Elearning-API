package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

@Entity //representara una tabla en la BD
@Table(name= "administrators") //nombre de la tabla
public class Administrator{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;

    @Column(nullable = false) //obligatorio
    private String name;

    @Column(nullable = false, unique = true) //obligatorio y unico
    private String email;
    private String password;
    private String surname;

    public Administrator() {}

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

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getSurname() {
        return surname;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }

}
