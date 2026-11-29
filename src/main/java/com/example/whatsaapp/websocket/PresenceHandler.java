package com.example.whatsaapp.websocket;

import com.example.whatsaapp.dto.UserOnlineEvent;
import com.example.whatsaapp.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PresenceHandler {

    private final MessageService messageService;


    @EventListener
    public void handleUserCameOnline(UserOnlineEvent event) {
        messageService.handleUserCameOnline(event.email());
    }
}
