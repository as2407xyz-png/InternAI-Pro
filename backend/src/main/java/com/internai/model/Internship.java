package com.internai.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
public class Internship {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String title,company,location,category;
 @Column(length=3000) private String description;
 @Column(length=1500) private String skills;
 private String stipend,workMode,duration;
 @Column(length=1500) private String eligibility;
 private LocalDate deadline;
 private String applicationUrl;
 private String source="InternAI";
 private String externalId;
 private boolean external=false;
 private LocalDate postedAt;
 private LocalDateTime lastCheckedAt;
 public Internship(){}
 public Internship(String title,String company,String location,String category,String description,String skills,String stipend,String workMode,String duration,String eligibility,LocalDate deadline,String applicationUrl){
  this.title=title;this.company=company;this.location=location;this.category=category;this.description=description;this.skills=skills;this.stipend=stipend;this.workMode=workMode;this.duration=duration;this.eligibility=eligibility;this.deadline=deadline;this.applicationUrl=applicationUrl;
 }
 public Long getId(){return id;} public String getTitle(){return title;} public String getCompany(){return company;} public String getLocation(){return location;}
 public String getCategory(){return category;} public String getDescription(){return description;} public String getSkills(){return skills;}
 public String getStipend(){return stipend;} public String getWorkMode(){return workMode;} public String getDuration(){return duration;}
 public String getEligibility(){return eligibility;} public LocalDate getDeadline(){return deadline;} public String getApplicationUrl(){return applicationUrl;}
 public String getSource(){return source;} public String getExternalId(){return externalId;} public boolean isExternal(){return external;} public LocalDate getPostedAt(){return postedAt;} public LocalDateTime getLastCheckedAt(){return lastCheckedAt;}
 public void setTitle(String v){title=v;} public void setCompany(String v){company=v;} public void setLocation(String v){location=v;}
 public void setCategory(String v){category=v;} public void setDescription(String v){description=v;} public void setSkills(String v){skills=v;}
 public void setStipend(String v){stipend=v;} public void setWorkMode(String v){workMode=v;} public void setDuration(String v){duration=v;}
 public void setEligibility(String v){eligibility=v;} public void setDeadline(LocalDate v){deadline=v;} public void setApplicationUrl(String v){applicationUrl=v;}
 public void setSource(String v){source=v;} public void setExternalId(String v){externalId=v;} public void setExternal(boolean v){external=v;} public void setPostedAt(LocalDate v){postedAt=v;} public void setLastCheckedAt(LocalDateTime v){lastCheckedAt=v;}
}
