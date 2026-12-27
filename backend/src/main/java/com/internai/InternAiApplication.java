package com.internai;

import com.internai.model.*;
import com.internai.repository.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;

@SpringBootApplication
public class InternAiApplication {
 public static void main(String[] args){SpringApplication.run(InternAiApplication.class,args);}
 @Bean CommandLineRunner seed(UserRepository users, InternshipRepository jobs, PasswordEncoder encoder,
                              org.springframework.core.env.Environment env){
  return args->{
   if(Boolean.parseBoolean(env.getProperty("app.seed-demo","false"))){
    if(users.findByEmail("student@internai.local").isEmpty())
      users.save(new User("Demo Student","student@internai.local",encoder.encode("Student@123"),"STUDENT","B.Tech Computer Science",2028,"Java,Python,SQL,Machine Learning,React,Git","India"));
    if(users.findByEmail("admin@internai.local").isEmpty())
      users.save(new User("InternAI Admin","admin@internai.local",encoder.encode("Admin@123"),"ADMIN","",0,"","India"));
   }
   if(jobs.count()==0 && Boolean.parseBoolean(env.getProperty("app.seed-demo","false"))){
    jobs.save(new Internship("Java Backend Intern","TechNova","Remote","Software Development","Build REST APIs, write tests and work with Spring Boot services.","Java,Spring Boot,REST API,SQL,Git","₹15,000/month","Remote","3 months","B.Tech CSE/IT or related; basic Java and OOP.",LocalDate.now().plusDays(24),"https://example.com/technova"));
    jobs.save(new Internship("AI/ML Research Intern","NeuralWorks","Bengaluru","Artificial Intelligence","Assist with data preparation, model evaluation and machine learning experiments.","Python,Machine Learning,NumPy,Pandas,SQL","₹20,000/month","Hybrid","6 months","CS/AI student; Python fundamentals.",LocalDate.now().plusDays(18),"https://example.com/neuralworks"));
    jobs.save(new Internship("Frontend Developer Intern","PixelCraft","Remote","Web Development","Create accessible responsive interfaces using React and TypeScript.","React,JavaScript,TypeScript,HTML,CSS,Git","₹12,000/month","Remote","3 months","Basic web development and a portfolio or project.",LocalDate.now().plusDays(32),"https://example.com/pixelcraft"));
    jobs.save(new Internship("Data Analyst Intern","Insight Labs","Noida","Data Analytics","Clean datasets, build dashboards and communicate business insights.","Python,SQL,Excel,Power BI,Statistics","₹18,000/month","On-site","4 months","Comfort with SQL and spreadsheets; analytical mindset.",LocalDate.now().plusDays(14),"https://example.com/insight"));
    jobs.save(new Internship("Cloud Engineering Intern","SkyGrid","Hyderabad","Cloud & DevOps","Support cloud deployments, CI pipelines and infrastructure automation.","Linux,AWS,Docker,Git,Python","₹16,000/month","Hybrid","4 months","Basic Linux and networking concepts.",LocalDate.now().plusDays(27),"https://example.com/skygrid"));
   }
  };
 }
}
