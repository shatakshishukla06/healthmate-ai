package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.AiConversation;
import com.healthmateai.healthmateai.entity.AiMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {
    List<AiMessage> findByConversationOrderByCreatedAtAsc(AiConversation conversation);
}
