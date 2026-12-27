package com.internai.controller;
import com.internai.model.User;
import com.internai.repository.UserRepository;
import com.internai.security.JwtService;
import com.internai.service.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController{
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;private final CurrentUserService current;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j,CurrentUserService c){users=u;encoder=e;jwt=j;current=c;}
 public record Register(@NotBlank String name,@Email @NotBlank String email,@Size(min=8) String password,@NotBlank String education,@NotNull Integer graduationYear,@NotBlank String skills,@NotBlank String location){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 private Map<String,Object> response(User u){return Map.of("token",jwt.generate(u.getEmail(),u.getRole()),"user",safe(u));}
 private Map<String,Object> safe(User u){return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole(),"education",u.getEducation()==null?"":u.getEducation(),"graduationYear",u.getGraduationYear()==null?0:u.getGraduationYear(),"skills",u.getSkills()==null?"":u.getSkills(),"location",u.getLocation()==null?"":u.getLocation(),"resumeFileName",u.getResumeFileName()==null?"":u.getResumeFileName());}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> register(@Valid @RequestBody Register r){
  if(users.existsByEmail(r.email().toLowerCase()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
  User u=new User(r.name(),r.email().toLowerCase(),encoder.encode(r.password()),"STUDENT",r.education(),r.graduationYear(),r.skills(),r.location());users.save(u);return response(u);
 }
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login r){
  User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(r.password(),u.getPassword()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");return response(u);
 }
 @GetMapping("/me") public Map<String,Object> me(){return safe(current.get());}
}
