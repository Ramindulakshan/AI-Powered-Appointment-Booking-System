package com.appointmentbooking.staff;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.DayOfWeek;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
public class StaffController{
 private final StaffRepository repo;StaffController(StaffRepository repo){this.repo=repo;}
 @GetMapping("/api/v1/staff") List<StaffView> publicList(@RequestParam(required=false) String serviceId){return (serviceId==null?repo.findByActiveTrue():repo.findByServiceIdsContainingAndActiveTrue(serviceId)).stream().map(StaffView::from).toList();}
 @GetMapping("/api/v1/admin/staff") List<StaffProfile> all(){return repo.findAll();}
 @PostMapping("/api/v1/admin/staff") @ResponseStatus(HttpStatus.CREATED) StaffProfile create(@Valid @RequestBody StaffRequest r){return repo.save(new StaffProfile(null,r.userId(),r.displayName(),r.serviceIds(),r.zoneId(),r.weeklySchedule(),true));}
 @PutMapping("/api/v1/admin/staff/{id}") StaffProfile update(@PathVariable String id,@Valid @RequestBody StaffRequest r){return repo.save(new StaffProfile(id,r.userId(),r.displayName(),r.serviceIds(),r.zoneId(),r.weeklySchedule(),r.active()));}
 record StaffRequest(String userId,@NotBlank String displayName,Set<String> serviceIds,@NotBlank String zoneId,Map<DayOfWeek,List<StaffProfile.WorkingPeriod>> weeklySchedule,boolean active){}
 record StaffView(String id,String displayName,Set<String> serviceIds,String zoneId){static StaffView from(StaffProfile p){return new StaffView(p.id(),p.displayName(),p.serviceIds(),p.zoneId());}}
}
