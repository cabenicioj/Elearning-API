package ar.edu.unnoba.pm2026.courses.model;

import jakarta.persistence.*;

import java.util.Date;

@Entity //representara una tabla en la BD
@Table(name="approvalrequests") //nombre de la tabla
public class ApprovalRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //atributo autoincremental
    private Long id;
    private Date requestDate;
    private Date resolutionDate;
    private String commentInstructor;
    private String commentAdmin;

    @Enumerated(EnumType.STRING) //enum en texto
    private StateAR state;

    @ManyToOne //N a 1
    @JoinColumn(name="course_id") //nombre de la columna fk
    private Course course;

    public ApprovalRequest() {
        this.state = StateAR.SUBMITTED;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Date getRequestDate() {
        return requestDate;
    }
    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public Date getResolutionDate() {
        return resolutionDate;
    }
    public void setResolutionDate(Date resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public String getCommentInstructor() {
        return commentInstructor;
    }
    public void setCommentInstructor(String commentInstructor) {
        this.commentInstructor = commentInstructor;
    }

    public String getCommentAdmin() {
        return commentAdmin;
    }
    public void setCommentAdmin(String commentAdmin) {
        this.commentAdmin = commentAdmin;
    }

    public StateAR getState() {
        return state;
    }
    public void setState(StateAR state) {
        this.state = state;
    }

    public Course getCourse() {
        return course;
    }
    public void setCourse(Course course) {this.course = course;}

}
