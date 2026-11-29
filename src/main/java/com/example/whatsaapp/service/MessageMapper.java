package com.example.whatsaapp.service;

import com.example.whatsaapp.dto.response.BasicMessageResponse;
import com.example.whatsaapp.entity.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class MessageMapper {

    public BasicMessageResponse toMessageResponse(Message message){
        return new BasicMessageResponse(
                message.getMessageId(),
                message.getContent(),
                message.getSender().getUserId(),
                message.getCreatedAt(),
                message.getMessageStatus(),
                message.getMessageType(),
                message.getMediaUrl()
        );
    }
}
