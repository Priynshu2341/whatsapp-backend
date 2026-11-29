package com.example.whatsaapp.service;

import com.example.whatsaapp.dto.response.ChatResponse;
import com.example.whatsaapp.entity.Chat;
import com.example.whatsaapp.entity.ChatUser;
import com.example.whatsaapp.entity.User;
import com.example.whatsaapp.repository.ChatRepository;
import com.example.whatsaapp.repository.ChatUserRepository;
import com.example.whatsaapp.repository.MessageRepository;
import com.example.whatsaapp.repository.UserRepository;
import com.example.whatsaapp.websocket.PresenceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;
    private final ChatUserRepository  chatUserRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final ChatMapper chatMapper;
    private final PresenceService presenceService;


    private String generateChatKey(Long id1, Long id2) {
             return id1 < id2 ? id1 + "-" + id2 : id2 + "-" + id1;
    }


    public Chat findOrCreateChat(User sender,User receiver) {
       String chatKey = generateChatKey(sender.getUserId(), receiver.getUserId());

       return chatRepository.findByChatKey(chatKey).orElseGet( () -> {
            Chat chat = Chat
                    .builder()
                    .chatKey(chatKey)
                    .createdAt(LocalDateTime.now())
                    .build();

            Chat savedChat = chatRepository.save(chat);

            var chat1 = new ChatUser(null,sender,savedChat,null);
            var chat2 = new ChatUser(null,receiver,savedChat,null);

          chatUserRepository.saveAll(List.of(chat1,chat2));
          savedChat.setUsers(List.of(chat1,chat2));
          return savedChat;
       });

    }


    public List<ChatResponse> findAllChats(Authentication authentication){
        String email = authentication.getName();
        User currentUser =  userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found"));
        List<ChatUser> chatUsers = chatUserRepository.findByUserOrderByLastMessage(currentUser);

          return chatUsers.stream().map(chatUser -> {
              Chat chat = chatUser.getChat();
               User otherUser = chat.getUsers().stream().map(ChatUser::getUser).filter(user -> !user.getUserId().equals(currentUser.getUserId())).findFirst()
                       .orElseThrow(() -> new EntityNotFoundException("User not found"));

               long unReadCount = messageRepository.countUnreadMessages(chatUser.getLastReadAt(),chat.getChatId(),currentUser.getUserId());
               boolean isUserOnline = presenceService.isUserOnline(otherUser.getEmail());
               var lastMessage = chat.getLastMessage() != null ? chat.getLastMessage() : "";
               return chatMapper.toChatResponse(chat,currentUser,lastMessage,unReadCount,isUserOnline);

          } ).toList();

    }

    public void markChatAsRead(String email,Long chatId){
        var user = userRepository.findByEmail(email).orElseThrow(()-> new EntityNotFoundException("User not found"));
        var chat = chatRepository.findById(chatId).orElseThrow(()-> new EntityNotFoundException("Chat not found"));
        ChatUser chatUser = chatUserRepository.findByChatAndUser(chat,user).orElseThrow(()-> new RuntimeException("ChatUser Not Found"));
        chatUser.setLastReadAt(LocalDateTime.now());
        chatUserRepository.save(chatUser);
    }



}
