package com.example.whatsaapp.service;

import com.example.whatsaapp.dto.response.ChatResponse;
import com.example.whatsaapp.entity.Chat;
import com.example.whatsaapp.entity.ChatUser;
import com.example.whatsaapp.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatMapper {

    public ChatResponse toChatResponse(Chat chat, User currentUser, String lastMessage, long unReadCount, boolean isUserOnline){
        ChatUser otherUser = chat.getUsers().stream().filter(
                u -> !u.getUser().getUserId().equals(currentUser.getUserId())).findFirst().orElseThrow();

        return new ChatResponse(
                chat.getChatId(),
                otherUser.getUser().getUserId(),
                otherUser.getUser().getEmail(),
                lastMessage,
                chat.getChatKey(),
                unReadCount,
                isUserOnline



        );
    }

}
