package com.internai.repository;
import com.internai.model.Internship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InternshipRepository extends JpaRepository<Internship,Long>{
 List<Internship> findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCaseOrSkillsContainingIgnoreCase(String a,String b,String c);
 java.util.Optional<Internship> findBySourceAndExternalId(String source,String externalId);
}
