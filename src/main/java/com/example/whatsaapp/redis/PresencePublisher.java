package com.example.whatsaapp.redis;

import com.example.whatsaapp.dto.PresenceEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PresencePublisher {

    private static final String TOPIC = "presence";
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;

    public void sendPresenceMessage(PresenceEvent presenceEvent) {
        try {
            String payload = objectMapper.writeValueAsString(presenceEvent);
            stringRedisTemplate.convertAndSend(TOPIC, payload);
        }catch (Exception e){
            throw new RuntimeException(e);
        }

    }

}
