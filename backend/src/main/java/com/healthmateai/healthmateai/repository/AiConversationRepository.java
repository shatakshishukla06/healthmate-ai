package com.healthmateai.healthmateai.repository;

import com.healthmateai.healthmateai.entity.AiConversation;
import com.healthmateai.healthmateai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {
    Optional<AiConversation> findByUser(User user);
}
