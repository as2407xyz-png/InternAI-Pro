package com.internai.service;
import com.internai.model.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;
@Service
public class MatchingService {
 private static final Set<String> STOP=Set.of("and","the","with","for","you","your","from","this","that","are","will","work","basic","experience","knowledge","intern","internship");
 public Map<String,Object> score(Internship job,String rawSkills,String resumeText){
  Set<String> student=Arrays.stream((rawSkills+" "+(resumeText==null?"":resumeText)).split("[,;\\n|]+"))
   .map(this::norm).filter(s->s.length()>1&&!STOP.contains(s)).collect(Collectors.toSet());
  Set<String> required=Arrays.stream((job.getSkills()==null?"":job.getSkills()).split(",")).map(this::norm).filter(s->!s.isBlank()).collect(Collectors.toCollection(LinkedHashSet::new));
  Set<String> matched=required.stream().filter(r->student.stream().anyMatch(s->s.equals(r)||s.contains(r)||r.contains(s))).collect(Collectors.toCollection(LinkedHashSet::new));
  int skillScore=required.isEmpty()?0:(int)Math.round(100.0*matched.size()/required.size());
  String corpus=norm(job.getTitle()+" "+job.getCategory()+" "+job.getDescription()+" "+job.getEligibility()+" "+job.getSkills());
  int keywordHits=0;for(String s:student)if(s.length()>2&&corpus.contains(s))keywordHits++;
  int score=Math.min(100,(int)Math.round(skillScore*.85+Math.min(15,keywordHits*3)));
  Map<String,Object> out=new LinkedHashMap<>();out.put("internship",job);out.put("matchScore",score);out.put("matchedSkills",matched);out.put("missingSkills",required.stream().filter(r->!matched.contains(r)).toList());out.put("explanation","Profile and resume skill overlap (85%) plus relevant role, description and eligibility keywords (up to 15%). This is an explainable local ranking score, not a hiring decision.");return out;
 }
 private String norm(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#. ]"," ").replaceAll("\\s+"," ").trim();}
}
