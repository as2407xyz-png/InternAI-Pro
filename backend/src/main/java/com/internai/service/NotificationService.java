package com.internai.service;
import com.internai.model.User;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class NotificationService{
 private final ObjectProvider<JavaMailSender> sender;
 public NotificationService(ObjectProvider<JavaMailSender> sender){this.sender=sender;}
 public void send(User user,String subject,String body){
  JavaMailSender mail=sender.getIfAvailable();
  if(mail==null)return;
  try{SimpleMailMessage m=new SimpleMailMessage();m.setTo(user.getEmail());m.setSubject(subject);m.setText(body);mail.send(m);}catch(Exception ignored){/* Optional SMTP: never break the core workflow. */}
 }
}
