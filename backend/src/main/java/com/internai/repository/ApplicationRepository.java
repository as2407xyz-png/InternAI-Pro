package com.internai.repository;
import com.internai.model.StudentApplication;
import com.internai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApplicationRepository extends JpaRepository<StudentApplication,Long>{
 List<StudentApplication> findByUserOrderByAppliedAtDesc(User user);
 boolean existsByUserAndInternshipId(User user,Long id);
 long countByStatus(String status);
}
