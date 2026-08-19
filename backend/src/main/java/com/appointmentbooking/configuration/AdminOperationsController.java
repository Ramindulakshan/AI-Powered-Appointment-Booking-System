package com.appointmentbooking.configuration;
import com.appointmentbooking.appointment.*;import com.appointmentbooking.servicecatalog.BookableServiceRepository;import com.appointmentbooking.staff.StaffRepository;import com.appointmentbooking.user.*;import java.util.*;import org.springframework.beans.factory.annotation.Value;import org.springframework.data.domain.*;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/admin")
public class AdminOperationsController{
 private final AppointmentRepository appointments;private final BookableServiceRepository services;private final StaffRepository staff;private final UserRepository users;private final boolean aiConfigured;
 AdminOperationsController(AppointmentRepository a,BookableServiceRepository s,StaffRepository st,UserRepository u,@Value("${spring.ai.openai.api-key:}") String aiKey){appointments=a;services=s;staff=st;users=u;aiConfigured=!aiKey.isBlank()&&!aiKey.equals("disabled");}
 @GetMapping("/dashboard/summary") Summary summary(){var all=appointments.findAll();return new Summary(all.size(),all.stream().filter(a->a.status()==Appointment.Status.CONFIRMED).count(),services.count(),staff.count(),users.count());}
 @GetMapping("/customers") Page<CustomerView> customers(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return users.findAll(PageRequest.of(page,Math.min(Math.max(size,1),100),Sort.by("fullName"))).map(CustomerView::from);}
 @GetMapping("/integrations") List<IntegrationView> integrations(){return List.of(new IntegrationView("mongodb","UP","System of record"),new IntegrationView("spring-ai",aiConfigured?"CONFIGURED":"DISABLED","Optional grounded language layer"),new IntegrationView("email","NOT_CONFIGURED","Provide PasswordResetDelivery implementation"),new IntegrationView("calendar","NOT_CONFIGURED","Calendar adapter not configured"));}
 record Summary(long appointments,long confirmedAppointments,long services,long staff,long users){}
 record CustomerView(String id,String email,String fullName,String phone,Set<UserAccount.Role> roles,boolean active){static CustomerView from(UserAccount u){return new CustomerView(u.id(),u.email(),u.fullName(),u.phone(),u.roles(),u.active());}}
 record IntegrationView(String name,String status,String detail){}
}
