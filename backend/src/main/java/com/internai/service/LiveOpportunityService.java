package com.internai.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.internai.model.Internship;
import com.internai.repository.InternshipRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
@Service
public class LiveOpportunityService {
 private static final String SOURCE="Youth4work";
 private static final Logger log=LoggerFactory.getLogger(LiveOpportunityService.class);
 private final ConcurrentMap<String,Long> refreshedAt=new ConcurrentHashMap<>();
 private final InternshipRepository jobs; private final RestClient http; private final boolean enabled;
 public LiveOpportunityService(InternshipRepository jobs,@Value("${app.sources.youth4work-enabled:true}") boolean enabled){this.jobs=jobs;this.enabled=enabled;this.http=RestClient.builder().baseUrl("https://mcp.youth4work.com").build();}
 public List<Internship> refresh(String query,String city){
  if(!enabled)return List.of(); String q=(query==null||query.isBlank())?"software developer":query.trim();String c=normalizeCity(city);String cacheKey=(q+"|"+c).toLowerCase(Locale.ROOT);long now=System.currentTimeMillis();Long previous=refreshedAt.get(cacheKey);if(previous!=null&&now-previous<60_000)return List.of();
  try{refreshedAt.put(cacheKey,now);Map<String,Object> body=new LinkedHashMap<>();body.put("query",q.substring(0,Math.min(q.length(),100)));if(!c.isBlank()&&!c.equalsIgnoreCase("India"))body.put("city",c);body.put("type","internship");body.put("page",1);
   JsonNode root=http.post().uri("/api/v1/public/tools/search_jobs").header("Accept","application/json").body(body).retrieve().body(JsonNode.class);JsonNode results=root==null?null:root.path("results");if(results==null||!results.isArray())return List.of();List<Internship> out=new ArrayList<>();
   for(JsonNode n:results){String ext=value(n,"id"),title=value(n,"title"),company=value(n,"company"),url=value(n,"url");if(ext.isBlank()||title.isBlank()||url.isBlank())continue;Internship j=jobs.findBySourceAndExternalId(SOURCE,ext).orElseGet(Internship::new);j.setSource(SOURCE);j.setExternalId(ext);j.setExternal(true);j.setTitle(title);j.setCompany(company.isBlank()?"Company not disclosed":company);String loc=value(n,"city");j.setLocation(loc.isBlank()?"India":loc);j.setWorkMode("Not specified");String skills=value(n,"skills");j.setSkills(skills.isBlank()?inferSkills(title+" "+value(n,"summary")):skills);j.setCategory(category(title+" "+skills));String desc=value(n,"description");if(desc.isBlank())desc=value(n,"summary");j.setDescription(desc.isBlank()?"Open the original listing to view the full internship description and eligibility.":desc);j.setEligibility("See eligibility and required qualifications on the original listing.");String salary=value(n,"salaryLakhsPerYear");j.setStipend(salary.isBlank()?"Not disclosed":"₹"+salary+" LPA");String exp=value(n,"experienceYears");j.setDuration(exp.isBlank()?"Not specified":exp+" experience");j.setPostedAt(parseDate(value(n,"posted")));j.setLastCheckedAt(LocalDateTime.now());j.setApplicationUrl(url);out.add(jobs.save(j));}return out;
  }catch(Exception ex){log.warn("Live internship provider unavailable: {}",ex.getMessage());return List.of();}
 }
 private String value(JsonNode n,String f){JsonNode v=n.path(f);return v.isMissingNode()||v.isNull()?"":v.asText("").trim();}
 private LocalDate parseDate(String v){try{return v.isBlank()?null:LocalDate.parse(v.substring(0,10));}catch(DateTimeParseException|IndexOutOfBoundsException e){return null;}}
 private String normalizeCity(String c){if(c==null)return "";String v=c.trim();if(v.contains(","))v=v.substring(0,v.indexOf(','));return v.equalsIgnoreCase("remote")||v.equalsIgnoreCase("all locations")||v.equalsIgnoreCase("India")?"":v;}
 private String inferSkills(String t){String[] known={"Java","Python","C++","C","SQL","React","JavaScript","TypeScript","Spring Boot","Machine Learning","Data Analysis","Excel","HTML","CSS","AWS","Docker","Git"};List<String> f=new ArrayList<>();for(String s:known)if(t.toLowerCase(Locale.ROOT).contains(s.toLowerCase(Locale.ROOT)))f.add(s);return String.join(",",f);}
 private String category(String t){String v=t.toLowerCase(Locale.ROOT);if(v.contains("machine learning")||v.contains("artificial intelligence")||v.contains("ai intern"))return "Artificial Intelligence";if(v.contains("data")||v.contains("analytics"))return "Data Analytics";if(v.contains("web")||v.contains("frontend")||v.contains("backend")||v.contains("software"))return "Software Development";if(v.contains("design"))return "Design";if(v.contains("marketing"))return "Marketing";return "Other";}
}
