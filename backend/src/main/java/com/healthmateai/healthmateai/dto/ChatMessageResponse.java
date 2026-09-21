package com.healthmateai.healthmateai.dto;

import com.healthmateai.healthmateai.entity.MessageRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ChatMessageResponse {
    private MessageRole role;
    private String content;
    private LocalDateTime timestamp;
}
