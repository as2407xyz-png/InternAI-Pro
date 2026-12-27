package com.internai.controller;
import com.internai.model.*;
import com.internai.repository.*;
import com.internai.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
@RestController @RequestMapping("/api")
public class StudentController{
 private final CurrentUserService current;private final UserRepository users;private final InternshipRepository jobs;private final ApplicationRepository apps;private final SavedRepository saved;private final MatchingService matching;private final NotificationService notifications;private final LiveOpportunityService live;private final ResumeAnalysisService resumeAnalysis;
 public StudentController(CurrentUserService c,UserRepository u,InternshipRepository j,ApplicationRepository a,SavedRepository s,MatchingService m,NotificationService n,LiveOpportunityService live,ResumeAnalysisService resumeAnalysis){current=c;users=u;jobs=j;apps=a;saved=s;matching=m;notifications=n;this.live=live;this.resumeAnalysis=resumeAnalysis;}
 @GetMapping("/profile") public Map<String,Object> profile(){User u=current.get();return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole(),"education",u.getEducation()==null?"":u.getEducation(),"graduationYear",u.getGraduationYear()==null?0:u.getGraduationYear(),"skills",u.getSkills()==null?"":u.getSkills(),"location",u.getLocation()==null?"":u.getLocation(),"resumeFileName",u.getResumeFileName()==null?"":u.getResumeFileName());}
 public record ProfileUpdate(@NotBlank String name,@NotBlank String education,@NotNull Integer graduationYear,@NotBlank String skills,@NotBlank String location){}
 @PutMapping("/profile")public Map<String,Object> update(@Valid @RequestBody ProfileUpdate p){User u=current.get();u.setName(p.name());u.setEducation(p.education());u.setGraduationYear(p.graduationYear());u.setSkills(p.skills());u.setLocation(p.location());users.save(u);return profile();}
 @GetMapping("/reminders/upcoming")public List<Internship> upcoming(){return jobs.findAll().stream().filter(j->j.getDeadline()!=null&&!j.getDeadline().isBefore(java.time.LocalDate.now())&&!j.getDeadline().isAfter(java.time.LocalDate.now().plusDays(7))).sorted(java.util.Comparator.comparing(Internship::getDeadline)).toList();}
 @GetMapping("/recommendations")public List<Map<String,Object>> rec(){User u=current.get();String q=u.getSkills()==null||u.getSkills().isBlank()?"software developer":Arrays.stream(u.getSkills().split(",")).limit(3).reduce((a,b)->a+" "+b).orElse("software developer");live.refresh(q,u.getLocation());return jobs.findAll().stream().filter(j->!j.isExternal()||j.getLastCheckedAt()!=null&&j.getLastCheckedAt().isAfter(java.time.LocalDateTime.now().minusHours(36))).map(j->matching.score(j,u.getSkills(),u.getResumeText())).sorted(Comparator.comparingInt((Map<String,Object>x)->(Integer)x.get("matchScore")).reversed()).toList();}
 @PostMapping("/resume/upload")public Map<String,Object> upload(@RequestParam("file") MultipartFile file,@RequestParam(value="aiConsent",defaultValue="false") boolean aiConsent)throws IOException{
  if(file.isEmpty()||file.getSize()>5*1024*1024)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Upload a non-empty PDF smaller than 5 MB");
  if(!"application/pdf".equalsIgnoreCase(file.getContentType())&&!file.getOriginalFilename().toLowerCase().endsWith(".pdf"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only PDF files are supported");
  String text;try(var doc=Loader.loadPDF(file.getBytes())){text=new PDFTextStripper().getText(doc);}
  if(text.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No selectable text found. Scanned PDFs need OCR.");
  User u=current.get();u.setResumeFileName(file.getOriginalFilename());u.setResumeText(text.substring(0,Math.min(text.length(),11000)));Map<String,Object> analysis=resumeAnalysis.analyze(text,aiConsent);
  Set<String> dictionary=new LinkedHashSet<>(Arrays.asList("Java","Python","C","C++","SQL","PostgreSQL","React","JavaScript","TypeScript","HTML","CSS","Spring Boot","Machine Learning","Artificial Intelligence","Pandas","NumPy","TensorFlow","AWS","Docker","Git","Linux","Power BI","Excel","Statistics"));
  List<String> extracted=new ArrayList<>();String lower=text.toLowerCase(Locale.ROOT);
  for(String skill:dictionary)if(Pattern.compile("(?i)(?<![a-z0-9])"+Pattern.quote(skill)+"(?![a-z0-9])").matcher(lower).find())extracted.add(skill);
  if(analysis.get("skills") instanceof List<?> aiSkills&&!aiSkills.isEmpty())extracted=aiSkills.stream().map(Object::toString).toList();if(!extracted.isEmpty())u.setSkills(String.join(",",extracted));users.save(u);
  return Map.of("fileName",u.getResumeFileName(),"extractedSkills",extracted,"analysis",analysis,"message","Resume parsed. Review the detected skills in your profile.");
 }
 @GetMapping("/resume/me")public Map<String,Object> resume(){User u=current.get();return Map.of("fileName",u.getResumeFileName()==null?"":u.getResumeFileName(),"uploaded",u.getResumeFileName()!=null&&!u.getResumeFileName().isBlank());}
 public record Apply(@NotNull Long internshipId){}
 @PostMapping("/applications")@ResponseStatus(HttpStatus.CREATED)public StudentApplication apply(@Valid @RequestBody Apply req){
  User u=current.get();Internship j=jobs.findById(req.internshipId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Internship not found"));
  if(apps.existsByUserAndInternshipId(u,j.getId()))throw new ResponseStatusException(HttpStatus.CONFLICT,"You have already applied");
  StudentApplication a=apps.save(new StudentApplication(u,j));notifications.send(u,"Application submitted: "+j.getTitle(),"Your application for "+j.getTitle()+" at "+j.getCompany()+" has been recorded.");return a;
 }
 @GetMapping("/applications/me")public List<StudentApplication> myApps(){return apps.findByUserOrderByAppliedAtDesc(current.get());}
 @GetMapping("/saved")public List<SavedInternship> mySaved(){return saved.findByUser(current.get());}
 @PostMapping("/saved/{id}")public Map<String,String> save(@PathVariable Long id){User u=current.get();Internship j=jobs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(saved.findByUserAndInternshipId(u,id).isEmpty())saved.save(new SavedInternship(u,j));return Map.of("status","saved");}
 @DeleteMapping("/saved/{id}")public Map<String,String> unsave(@PathVariable Long id){saved.findByUserAndInternshipId(current.get(),id).ifPresent(saved::delete);return Map.of("status","removed");}
}
