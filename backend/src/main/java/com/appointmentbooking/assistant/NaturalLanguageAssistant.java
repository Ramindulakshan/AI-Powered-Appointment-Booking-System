package com.appointmentbooking.assistant;
import java.util.Optional;import org.springframework.ai.chat.client.ChatClient;import org.springframework.beans.factory.ObjectProvider;import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;
@Service class NaturalLanguageAssistant{
 private final ObjectProvider<ChatClient.Builder> builders;private final AssistantTools tools;private final boolean enabled;
 NaturalLanguageAssistant(ObjectProvider<ChatClient.Builder> builders,AssistantTools tools,@Value("${spring.ai.openai.api-key:}") String key){this.builders=builders;this.tools=tools;this.enabled=!key.isBlank()&&!key.equals("disabled");}
 Optional<String> answer(String message){if(!enabled)return Optional.empty();var builder=builders.getIfAvailable();if(builder==null)return Optional.empty();try{return Optional.ofNullable(builder.build().prompt().system("You are an appointment assistant. Use searchAvailability for every availability claim. Never claim a booking was changed. Ask for explicit confirmation before consequential actions.").user(message).tools(tools).call().content());}catch(RuntimeException unavailable){return Optional.empty();}}
}
