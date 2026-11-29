package com.example.whatsaapp.websocket;

import com.example.whatsaapp.dto.PresenceEvent;
import com.example.whatsaapp.dto.UserOnlineEvent;
import com.example.whatsaapp.entity.OnlineStatus;
import com.example.whatsaapp.redis.PresencePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class PresenceService {

    private static final Duration PRESENCE_TTL = Duration.ofSeconds(30);
    private final StringRedisTemplate stringRedisTemplate;
    private final PresencePublisher presencePublisher;
    private final ApplicationEventPublisher applicationEventPublisher;


   public String getPresenceKey(String email){
       return "presence: " + email;
   }


   public boolean isUserOnline(String email){
       return Boolean.TRUE.equals(stringRedisTemplate.hasKey(getPresenceKey(email)));
   }

    @EventListener
    public void handleUserConnected(SessionConnectedEvent event){
       StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
       Principal user = accessor.getUser();
       if(user==null) return;
       String email = user.getName();

       Long connections = stringRedisTemplate.opsForValue().increment(getPresenceKey(email));
       log.info("Connected to " + email + " with " + connections + " connections");
       stringRedisTemplate.expire(getPresenceKey(email),PRESENCE_TTL);
       boolean wasOffline = connections != null && connections == 1;

       if (wasOffline){
          presencePublisher.sendPresenceMessage(new PresenceEvent(email, OnlineStatus.ONLINE));
          applicationEventPublisher.publishEvent(new UserOnlineEvent(email));
       }
   }

   @EventListener
    public void handleUserDisconnected(SessionDisconnectEvent event){
       StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
       Principal user = accessor.getUser();
       if(user==null) return;
       String email = user.getName();

       Long connections = stringRedisTemplate.opsForValue().decrement(getPresenceKey(email));
       boolean isOffline = connections == null || connections <= 0;

       if(isOffline){
           presencePublisher.sendPresenceMessage(new PresenceEvent(email, OnlineStatus.OFFLINE));
           applicationEventPublisher.publishEvent(new UserOnlineEvent(email));
       }
   }

    @Scheduled(fixedRate = 15000)
    public void refreshPresenceTTL(){
        Set<String> keys = stringRedisTemplate.keys("presence:*");
        if (keys == null ) return;
        for (String key : keys) {
            stringRedisTemplate.expire(key,PRESENCE_TTL);
        }
    }


}
