package com.example.whatsaapp.websocket;

import com.example.whatsaapp.dto.request.ChatOpenRequest;
import com.example.whatsaapp.repository.UserRepository;
import com.example.whatsaapp.service.ChatService;
import com.example.whatsaapp.service.MessageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final UserRepository userRepository;
    private final ChatSessionService chatSessionService;
    private final MessageService messageService;
    private final ChatService chatService;


    @MessageMapping("/chat.open")
    public void openChat(ChatOpenRequest chatOpenRequest, Authentication authentication) {
         String email = authentication.getName();
         var user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("User not found"));

         Long userID = user.getUserId();
         Long chatId = chatOpenRequest.chatId();

         chatSessionService.setActiveChats(userID,chatId);
         messageService.markAsSeen(chatId,userID);
         chatService.markChatAsRead(email,chatId);
    }

    @MessageMapping("/chat.close")
    public void closeChat(Authentication authentication) {
        String email = authentication.getName();
        var user =  userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("User not found"));
        chatSessionService.clearActiveChats(user.getUserId());

    }


}
