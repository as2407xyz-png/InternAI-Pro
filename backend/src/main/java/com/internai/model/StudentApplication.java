package com.internai.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="student_applications",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","internship_id"}))
public class StudentApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User user;
 @ManyToOne(optional=false) private Internship internship;
 private String status;
 private LocalDateTime appliedAt;
 protected StudentApplication(){}
 public StudentApplication(User user,Internship internship){this.user=user;this.internship=internship;this.status="Applied";this.appliedAt=LocalDateTime.now();}
 public Long getId(){return id;} public User getUser(){return user;} public Internship getInternship(){return internship;}
 public String getStatus(){return status;} public LocalDateTime getAppliedAt(){return appliedAt;} public void setStatus(String v){status=v;}
}
