package com.internai.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="saved_internships",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","internship_id"}))
public class SavedInternship {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User user;
 @ManyToOne(optional=false) private Internship internship;
 private LocalDateTime savedAt;
 protected SavedInternship(){}
 public SavedInternship(User u,Internship i){user=u;internship=i;savedAt=LocalDateTime.now();}
 public Long getId(){return id;} public Internship getInternship(){return internship;} public LocalDateTime getSavedAt(){return savedAt;}
}
