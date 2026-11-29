package com.example.whatsaapp.controller;

import com.example.whatsaapp.dto.request.TypingIndicatorRequest;
import com.example.whatsaapp.dto.response.TypingIndicatorResponse;
import com.example.whatsaapp.entity.User;
import com.example.whatsaapp.repository.ChatRepository;
import com.example.whatsaapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
public class TypingController {

    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;


    @MessageMapping("/chat.typing")
    public void handleTyping(TypingIndicatorRequest request, Principal principal){
        String email = principal.getName();
        User sender = userRepository.findByEmail(email).orElseThrow();

        TypingIndicatorResponse response = new TypingIndicatorResponse(
                request.chatId(),
                sender.getUserId(),
                request.typing()
        );

        messagingTemplate.convertAndSend("/topic/chat/" + request.chatId() + "/typing", response);

    }
}
