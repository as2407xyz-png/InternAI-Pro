package com.internai.repository;
import com.internai.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface SavedRepository extends JpaRepository<SavedInternship,Long>{
 List<SavedInternship> findByUser(User user);
 Optional<SavedInternship> findByUserAndInternshipId(User user,Long id);
}
