package com.museum.ticketing.repository;

import com.museum.ticketing.entity.ChatConversation;
import com.museum.ticketing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {
    Optional<ChatConversation> findBySessionId(String sessionId);
    
    List<ChatConversation> findByUserOrderByCreatedAtDesc(User user);
    
    List<ChatConversation> findByStatusOrderByUpdatedAtDesc(ChatConversation.ConversationStatus status);
}