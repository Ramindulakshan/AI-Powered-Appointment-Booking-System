package com.appointmentbooking.assistant;
import com.appointmentbooking.appointment.AppointmentView;import jakarta.validation.Valid;import jakarta.validation.constraints.NotBlank;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/assistant")
public class AssistantController{
 private final AssistantService service;private final NaturalLanguageAssistant natural;AssistantController(AssistantService s,NaturalLanguageAssistant natural){service=s;this.natural=natural;}
 @PostMapping("/chat") AssistantService.AssistantResponse chat(Authentication a,@Valid @RequestBody AssistantService.AssistantRequest r){return service.search(a.getName(),r);}
 @PostMapping("/actions/{id}/confirm") AppointmentView confirm(Authentication a,@PathVariable String id,@RequestHeader("Idempotency-Key") @NotBlank String key){return AppointmentView.from(service.confirm(a.getName(),id,key));}
 @PostMapping("/natural") NaturalResponse natural(@Valid @RequestBody NaturalRequest request){return natural.answer(request.message()).map(x->new NaturalResponse(x,true)).orElseGet(()->new NaturalResponse("AI language service is unavailable. Use the structured chat endpoint to search live availability.",false));}
 record NaturalRequest(@NotBlank @jakarta.validation.constraints.Size(max=2000) String message){} record NaturalResponse(String message,boolean modelUsed){}
}
