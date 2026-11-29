package com.example.whatsaapp.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;


@Builder
public class ErrorResponse {
    private int status;

    private String content;

    private LocalDateTime localDateTime;
}
