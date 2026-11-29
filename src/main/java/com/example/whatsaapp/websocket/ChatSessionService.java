package com.example.whatsaapp.websocket;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatSessionService {


    public final Map<Long,Long> activeChats= new ConcurrentHashMap<>();

    public void setActiveChats(Long userID,Long chatID){
        activeChats.put(userID,chatID);
    }

    public void clearActiveChats(Long userID){
        activeChats.remove(userID);
    }

    public Long getActiveChats(Long userID){
        return activeChats.get(userID);
    }

}
