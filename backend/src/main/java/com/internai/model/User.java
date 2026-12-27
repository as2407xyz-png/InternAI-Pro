package com.internai.model;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Table(name="app_users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name;
 @Column(unique=true,nullable=false) private String email;
 @JsonIgnore @Column(nullable=false) private String password;
 private String role;
 private String education;
 private Integer graduationYear;
 @Column(length=1500) private String skills;
 private String location;
 private String resumeFileName;
 @JsonIgnore @Column(length=12000) private String resumeText;
 protected User(){}
 public User(String name,String email,String password,String role,String education,Integer graduationYear,String skills,String location){
  this.name=name;this.email=email;this.password=password;this.role=role;this.education=education;this.graduationYear=graduationYear;this.skills=skills;this.location=location;
 }
 public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
 public String getPassword(){return password;} public String getRole(){return role;} public String getEducation(){return education;}
 public Integer getGraduationYear(){return graduationYear;} public String getSkills(){return skills;} public String getLocation(){return location;}
 public String getResumeFileName(){return resumeFileName;} public String getResumeText(){return resumeText;}
 public void setName(String v){name=v;} public void setEducation(String v){education=v;} public void setGraduationYear(Integer v){graduationYear=v;}
 public void setSkills(String v){skills=v;} public void setLocation(String v){location=v;}
 public void setResumeFileName(String v){resumeFileName=v;} public void setResumeText(String v){resumeText=v;}
}
