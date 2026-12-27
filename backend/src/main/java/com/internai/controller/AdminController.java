package com.internai.controller;
import com.internai.model.*;
import com.internai.repository.*;
import com.internai.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController{
 private final InternshipRepository jobs;private final UserRepository users;private final ApplicationRepository apps;private final NotificationService mail;
 public AdminController(InternshipRepository j,UserRepository u,ApplicationRepository a,NotificationService m){jobs=j;users=u;apps=a;mail=m;}
 public record JobRequest(@NotBlank String title,@NotBlank String company,@NotBlank String location,@NotBlank String category,@NotBlank String description,@NotBlank String skills,@NotBlank String stipend,@NotBlank String workMode,@NotBlank String duration,@NotBlank String eligibility,@NotNull LocalDate deadline,String applicationUrl){}
 @PostMapping("/internships")@ResponseStatus(HttpStatus.CREATED)public Internship create(@Valid @RequestBody JobRequest r){return jobs.save(build(r,new Internship()));}
 @PutMapping("/internships/{id}")public Internship update(@PathVariable Long id,@Valid @RequestBody JobRequest r){Internship j=jobs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));return jobs.save(build(r,j));}
 private Internship build(JobRequest r,Internship j){j.setTitle(r.title());j.setCompany(r.company());j.setLocation(r.location());j.setCategory(r.category());j.setDescription(r.description());j.setSkills(r.skills());j.setStipend(r.stipend());j.setWorkMode(r.workMode());j.setDuration(r.duration());j.setEligibility(r.eligibility());j.setDeadline(r.deadline());j.setApplicationUrl(r.applicationUrl());return j;}
 @DeleteMapping("/internships/{id}")public Map<String,String> delete(@PathVariable Long id){if(!jobs.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND);jobs.deleteById(id);return Map.of("status","deleted");}
 @GetMapping("/applications")public List<StudentApplication> allApps(){return apps.findAll();}
 public record StatusRequest(@NotBlank String status){}
 @PutMapping("/applications/{id}/status")public StudentApplication status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){StudentApplication a=apps.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!Set.of("Applied","Under Review","Shortlisted","Rejected","Accepted").contains(r.status()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");a.setStatus(r.status());StudentApplication saved=apps.save(a);mail.send(a.getUser(),"Application status updated","Your application for "+a.getInternship().getTitle()+" is now: "+r.status());return saved;}
 @GetMapping("/students")public List<Map<String,Object>> students(){return users.findAll().stream().filter(u->u.getRole().equals("STUDENT")).map(u->Map.<String,Object>of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"education",u.getEducation()==null?"":u.getEducation(),"graduationYear",u.getGraduationYear()==null?0:u.getGraduationYear(),"skills",u.getSkills()==null?"":u.getSkills())).toList();}
 @GetMapping("/stats")public Map<String,Object> stats(){return Map.of("internships",jobs.count(),"students",users.countByRole("STUDENT"),"applications",apps.count(),"shortlisted",apps.countByStatus("Shortlisted"));}
}
