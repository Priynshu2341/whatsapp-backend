package com.example.whatsaapp.controller;

import com.example.whatsaapp.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/chats")
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/all")
    public ResponseEntity<?> getAllChats(Authentication authentication) {
        return ResponseEntity.ok(chatService.findAllChats(authentication));
    }

    @PostMapping("/read/{chatId}")
    public ResponseEntity<?> readChat(Authentication authentication, @PathVariable("chatId") Long chatId) {
        chatService.markChatAsRead(authentication.getName(),chatId);
        return ResponseEntity.ok().build();
    }

}
