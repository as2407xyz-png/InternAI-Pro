package com.internai.service;
import com.internai.model.User;
import com.internai.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
@Service
public class CurrentUserService{
 private final UserRepository users;
 public CurrentUserService(UserRepository users){this.users=users;}
 public User get(){String email=SecurityContextHolder.getContext().getAuthentication().getName();return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(UNAUTHORIZED));}
}
