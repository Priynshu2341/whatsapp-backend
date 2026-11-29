package com.example.whatsaapp.websocket;

import com.example.whatsaapp.security.CustomUserDetails;
import com.example.whatsaapp.security.JwtUtility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtUtility jwtUtility;
    private final CustomUserDetails  customUserDetails;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
         if (accessor == null) {
            return message;
         }

        if(StompCommand.CONNECT.equals(accessor.getCommand())) {
          String authHeader =accessor.getFirstNativeHeader("Authorization");

           if (authHeader == null || !authHeader.startsWith("Bearer ")) {
              log.warn("Authorization header is invalid");
              return message;
           }

           try {
               String token = authHeader.substring(7);
               String email = jwtUtility.getUsernameFromToken(token);
               UserDetails userDetails = customUserDetails.loadUserByUsername(email);
               UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
               accessor.setUser(authentication);
               log.info("User {} authenticated successfully", email);
           }catch (Exception e){
              log.error(e.getMessage());
           }
        }
        return message;
    }
}
