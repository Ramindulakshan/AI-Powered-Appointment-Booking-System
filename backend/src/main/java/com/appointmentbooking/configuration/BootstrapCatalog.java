package com.appointmentbooking.configuration;

import com.appointmentbooking.servicecatalog.BookableService;
import com.appointmentbooking.servicecatalog.BookableServiceRepository;
import com.appointmentbooking.staff.StaffProfile;
import com.appointmentbooking.staff.StaffRepository;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component @ConditionalOnProperty(name="app.seed-enabled",havingValue="true")
class BootstrapCatalog implements ApplicationRunner {
  private final BookableServiceRepository services;private final StaffRepository staff;
  BootstrapCatalog(BookableServiceRepository services,StaffRepository staff){this.services=services;this.staff=staff;}
  @Override public void run(ApplicationArguments args){if(services.count()>0||staff.count()>0)return;var now=Instant.now();var consultation=services.save(new BookableService(null,"general consultation","General consultation","A focused introductory appointment.",30,300000,"LKR",true,now,now,null));var assessment=services.save(new BookableService(null,"wellness assessment","Wellness assessment","A complete wellbeing and lifestyle assessment.",60,650000,"LKR",true,now,now,null));var schedule=new EnumMap<DayOfWeek,List<StaffProfile.WorkingPeriod>>(DayOfWeek.class);for(var day:List.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY))schedule.put(day,List.of(new StaffProfile.WorkingPeriod(LocalTime.of(9,0),LocalTime.of(17,0))));staff.save(new StaffProfile(null,null,"Dr. Anika Silva",Set.of(consultation.id(),assessment.id()),"Asia/Colombo",schedule,true,now,now,null));}
}
