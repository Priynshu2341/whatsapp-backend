package com.example.whatsaapp.redis;

import com.example.whatsaapp.dto.PresenceEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PresenceSubscriber {

         private final ObjectMapper objectMapper;
         private final SimpMessagingTemplate simpMessagingTemplate;


         public void handle(String message){
            try {
                PresenceEvent event = objectMapper.readValue(message, PresenceEvent.class);
                simpMessagingTemplate.convertAndSend("/topic/presence", event);
            }catch (Exception e){
                throw new RuntimeException(e);
            }
         }
}
