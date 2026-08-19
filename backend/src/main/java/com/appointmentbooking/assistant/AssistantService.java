package com.appointmentbooking.assistant;
import com.appointmentbooking.appointment.*;import com.appointmentbooking.availability.AvailabilityService;import com.appointmentbooking.shared.ApiException;import java.time.*;import java.util.*;import org.springframework.http.HttpStatus;import org.springframework.stereotype.Service;
@Service
public class AssistantService{
 private final AvailabilityService availability;private final PendingAssistantActionRepository actions;private final AppointmentService appointments;
 AssistantService(AvailabilityService availability,PendingAssistantActionRepository actions,AppointmentService appointments){this.availability=availability;this.actions=actions;this.appointments=appointments;}
 public AssistantResponse search(String user,AssistantRequest request){
  if(request.serviceId()==null||request.date()==null)return new AssistantResponse("Please choose a service and date so I can check live availability.",List.of(),null,false);
  var slots=availability.find(request.serviceId(),request.date(),request.staffId()).stream().limit(5).toList();
  if(slots.isEmpty())return new AssistantResponse("I could not find an available slot for that date.",slots,null,false);
  if(request.selectedStartTime()==null)return new AssistantResponse("I found these live appointment options.",slots,null,false);
  var selected=slots.stream().filter(s->s.startTime().equals(request.selectedStartTime())).findFirst().orElseThrow(()->new ApiException(HttpStatus.CONFLICT,"SLOT_UNAVAILABLE","The requested slot is not in the current grounded availability results"));
  var pending=actions.save(new PendingAssistantAction(null,user,"BOOK",request.serviceId(),selected.staffId(),selected.startTime(),request.notes(),Instant.now().plus(Duration.ofMinutes(10)),false,null));
  return new AssistantResponse("This appointment is ready to book. Please explicitly confirm.",List.of(selected),pending.id(),true);
 }
 public Appointment confirm(String user,String actionId,String idempotencyKey){var action=actions.findById(actionId).filter(a->a.userId().equals(user)&&!a.consumed()&&a.expiresAt().isAfter(Instant.now())).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"ACTION_NOT_FOUND","Pending assistant action was not found or expired"));var claimed=actions.save(new PendingAssistantAction(action.id(),action.userId(),action.type(),action.serviceId(),action.staffId(),action.startTime(),action.notes(),action.expiresAt(),true,action.version()));try{return appointments.book(user,claimed.serviceId(),claimed.staffId(),claimed.startTime(),claimed.notes(),idempotencyKey);}catch(RuntimeException failure){try{actions.save(new PendingAssistantAction(claimed.id(),claimed.userId(),claimed.type(),claimed.serviceId(),claimed.staffId(),claimed.startTime(),claimed.notes(),claimed.expiresAt(),false,claimed.version()));}catch(RuntimeException ignored){}throw failure;}}
 public record AssistantRequest(String message,String serviceId,LocalDate date,String staffId,Instant selectedStartTime,String notes){}
 public record AssistantResponse(String message,List<AvailabilityService.Slot> options,String pendingActionId,boolean requiresConfirmation){}
}
